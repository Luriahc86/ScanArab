"""QARI-OCR image preprocessing, llama-server requests, and response parsing."""

from __future__ import annotations

import base64
import json
import re
import time
from pathlib import Path
from typing import Any

import requests
from PIL import Image, UnidentifiedImageError

from config import Settings, get_settings
from schemas import OCRResponse


PROMPT = """Recognize the Arabic text in the image and return a faithful transcription plus a vocalized version.

Return ONLY this JSON structure:

{
  "word": "",
  "harakat": "",
  "confidence": 0.0
}

Requirements:
1. word = the recognized Arabic text with all Arabic diacritic marks removed.
2. harakat = the same recognized Arabic text, with Arabic tashkeel (short vowels, tanwin,
   shadda, sukun, and dagger alif) added to the letters where the reading can be inferred.
3. Preserve any diacritics visible in the image. If the image is unvocalized, provide the
   most likely standard Arabic vocalization from the word and its visible context.
4. Keep the letters, words, order, and punctuation in word and harakat identical; only
   diacritic marks may differ. Never translate or rewrite the text.
5. Only transcribe Arabic-script text actually visible in the image. Never translate,
   transliterate, or convert Latin-script Indonesian or English into Arabic.
6. If there is no visible Arabic-script text, return exactly
   {"word":"", "harakat":"", "confidence":0.0}. Do not guess or invent text.
7. If a reading is genuinely ambiguous, choose the most likely reading and lower confidence.
8. Do not describe the image or output markdown. Output JSON only.
"""

HARAKAT_PROMPT = """Add Arabic tashkeel to the exact Arabic transcription below.

Return ONLY this JSON structure:
{{"harakat":""}}

Transcription: {word}

Requirements:
1. Preserve every base letter, word, order, and punctuation exactly. Add diacritics only.
2. Add the most likely Arabic short vowels, tanwin, shadda, sukun, and dagger alif.
3. Use the supplied word as the source of truth; do not correct, rewrite, or translate it.
4. Return a non-empty vocalized form. If a reading is ambiguous, choose the most common
   standard reading.
"""

ARABIC_DIACRITICS = re.compile(
    r"[\u0610-\u061A"
    r"\u064B-\u065F"
    r"\u0670"
    r"\u06D6-\u06ED]"
)


class QariServiceError(RuntimeError):
    """A client-safe error raised by the QARI service."""


class ModelServerUnavailable(QariServiceError):
    pass


class ModelServerTimeout(QariServiceError):
    pass


class InvalidInferenceResponse(QariServiceError):
    pass


class InvalidImage(QariServiceError):
    pass


def remove_harakat(text: str) -> str:
    return ARABIC_DIACRITICS.sub("", text).strip()


def contains_harakat(text: str) -> bool:
    return bool(ARABIC_DIACRITICS.search(text))


def normalize_ocr_fields(word_text: str, harakat_text: str) -> tuple[str, str, str]:
    """Keep base text aligned and label whether model vocalization was usable."""
    word = remove_harakat(word_text)
    harakat = harakat_text.strip() or word_text.strip()
    normalize_base = lambda value: re.sub(r"\s+", " ", remove_harakat(value)).strip()
    if not word and not harakat:
        return "", "", "no_diacritics"
    if not word:
        raise InvalidInferenceResponse("The model returned an empty OCR word with non-empty harakat.")
    if normalize_base(word) != normalize_base(harakat):
        return word, word, "fallback_unvocalized"
    status = "vocalized" if contains_harakat(harakat) else "no_diacritics"
    return word, harakat, status


def extract_json_output(text: str) -> dict[str, Any] | None:
    """Return the last complete OCR-shaped JSON object from model output."""
    for candidate in reversed(re.findall(r"\{.*?\}", text, re.DOTALL)):
        try:
            data = json.loads(candidate)
        except json.JSONDecodeError:
            continue
        if isinstance(data, dict) and all(key in data for key in ("word", "harakat", "confidence")):
            return data
    return None


def extract_harakat_output(text: str) -> str | None:
    """Extract the diacritized string from the second-pass model response."""
    for candidate in reversed(re.findall(r"\{.*?\}", text, re.DOTALL)):
        try:
            data = json.loads(candidate)
        except json.JSONDecodeError:
            continue
        harakat = data.get("harakat") if isinstance(data, dict) else None
        if isinstance(harakat, str) and harakat.strip():
            return harakat.strip()
    return None


def preprocess_image(image_path: str | Path) -> Path:
    """Scale images proportionally to a 300-pixel longest side for OCR."""
    source = Path(image_path)
    output = source.with_name(f"{source.name}_resized.jpg")
    try:
        with Image.open(source) as image:
            rgb = image.convert("RGB")
            longest = max(rgb.size)
            if longest < 300:
                scale = 300 / longest
                size = tuple(max(1, round(dimension * scale)) for dimension in rgb.size)
                rgb = rgb.resize(size, Image.Resampling.LANCZOS)
            else:
                rgb.thumbnail((300, 300), Image.Resampling.LANCZOS)
            rgb.save(output, "JPEG", quality=90)
    except (OSError, UnidentifiedImageError) as exc:
        raise InvalidImage("The uploaded file is not a valid image.") from exc
    return output


class QariService:
    def __init__(self, settings: Settings | None = None) -> None:
        self.settings = settings or get_settings()

    def check_ready(self) -> bool:
        try:
            response = requests.get(
                f"{self.settings.llama_server_url.rstrip('/')}/v1/models",
                timeout=self.settings.qari_ready_timeout_seconds,
            )
            return response.status_code == 200
        except requests.RequestException:
            return False

    def _chat_completion(self, messages: list[dict[str, Any]], max_tokens: int) -> tuple[str, float]:
        """Send one request to the already-running persistent llama-server model."""
        started = time.perf_counter()
        try:
            response = requests.post(
                f"{self.settings.llama_server_url.rstrip('/')}/v1/chat/completions",
                json={"messages": messages, "temperature": 0.1, "max_tokens": max_tokens},
                timeout=self.settings.qari_inference_timeout_seconds,
            )
            response.raise_for_status()
        except requests.Timeout as exc:
            raise ModelServerTimeout("The model server did not respond before the inference timeout.") from exc
        except requests.RequestException as exc:
            raise ModelServerUnavailable(
                "The model server is unavailable. Start llama-server and verify its URL."
            ) from exc

        latency = time.perf_counter() - started
        try:
            content = response.json()["choices"][0]["message"]["content"]
        except (ValueError, KeyError, IndexError, TypeError) as exc:
            raise InvalidInferenceResponse("The model server returned an invalid inference response.") from exc
        return str(content), latency

    def run_qari(self, image_path: str | Path) -> OCRResponse:
        processed_image: Path | None = None
        try:
            processed_image = preprocess_image(image_path)
            image_b64 = base64.b64encode(processed_image.read_bytes()).decode("utf-8")
            messages = [{"role": "user", "content": [
                    {"type": "text", "text": PROMPT},
                    {"type": "image_url", "image_url": {
                        "url": f"data:image/jpeg;base64,{image_b64}"
                    }},
                ]}]
            content, latency = self._chat_completion(messages, max_tokens=128)

            parsed = extract_json_output(str(content))
            if parsed is None:
                raise InvalidInferenceResponse("The model output did not contain the required OCR JSON.")
            try:
                confidence = float(parsed["confidence"])
            except (TypeError, ValueError, KeyError) as exc:
                raise InvalidInferenceResponse("The model returned an invalid confidence value.") from exc
            if not 0.0 <= confidence <= 1.0:
                raise InvalidInferenceResponse("The model returned confidence outside the 0 to 1 range.")

            try:
                word, harakat, harakat_status = normalize_ocr_fields(
                    str(parsed["word"]), str(parsed["harakat"])
                )
            except InvalidInferenceResponse:
                raise

            # The vision OCR call can omit tashkeel for unvocalized images. Ask the same
            # persistent model for a text-only diacritization pass, then validate that it
            # changed diacritics only. A failed or invalid pass must not lose valid OCR.
            if word and harakat_status == "no_diacritics":
                try:
                    harakat_content, harakat_latency = self._chat_completion(
                        [{"role": "user", "content": HARAKAT_PROMPT.format(word=word)}],
                        max_tokens=128,
                    )
                    latency += harakat_latency
                    proposed_harakat = extract_harakat_output(harakat_content)
                    if proposed_harakat:
                        word, harakat, harakat_status = normalize_ocr_fields(word, proposed_harakat)
                except QariServiceError:
                    # Keep the reliable raw OCR result if best-effort diacritization fails.
                    pass

            return OCRResponse(
                word=word,
                harakat=harakat,
                harakat_status=harakat_status,
                confidence=confidence,
                latency_sec=round(latency, 2),
            )
        finally:
            if processed_image is not None:
                processed_image.unlink(missing_ok=True)


def run_qari(image_path: str | Path) -> dict[str, Any]:
    """Compatibility function matching the validated reference implementation."""
    return QariService().run_qari(image_path).model_dump()
