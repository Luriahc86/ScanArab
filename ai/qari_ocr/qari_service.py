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


PROMPT = """Perform exact Arabic OCR.

Return ONLY this JSON structure:

{
  "word": "",
  "harakat": "",
  "confidence": 0.0
}

Requirements:
1. word = Arabic text without diacritics.
2. harakat = Arabic text preserving visible diacritics.
3. confidence = recognition confidence between 0 and 1.
4. Do not translate.
5. Do not describe the image.
6. Do not output markdown.
7. Output JSON only.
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


def preprocess_image(image_path: str | Path) -> Path:
    """Preserve the validated experiment preprocessing in a temporary JPEG beside input."""
    source = Path(image_path)
    output = source.with_name(f"{source.name}_resized.jpg")
    try:
        with Image.open(source) as image:
            rgb = image.convert("RGB")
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

    def run_qari(self, image_path: str | Path) -> OCRResponse:
        processed_image: Path | None = None
        try:
            processed_image = preprocess_image(image_path)
            image_b64 = base64.b64encode(processed_image.read_bytes()).decode("utf-8")
            payload = {
                "messages": [{"role": "user", "content": [
                    {"type": "text", "text": PROMPT},
                    {"type": "image_url", "image_url": {
                        "url": f"data:image/jpeg;base64,{image_b64}"
                    }},
                ]}],
                "temperature": 0.1,
                "max_tokens": 128,
            }
            started = time.perf_counter()
            try:
                response = requests.post(
                    f"{self.settings.llama_server_url.rstrip('/')}/v1/chat/completions",
                    json=payload,
                    timeout=self.settings.qari_inference_timeout_seconds,
                )
                response.raise_for_status()
            except requests.Timeout as exc:
                raise ModelServerTimeout("The model server did not respond before the inference timeout.") from exc
            except requests.RequestException as exc:
                raise ModelServerUnavailable("The model server is unavailable. Start llama-server and verify its URL.") from exc

            latency = time.perf_counter() - started
            try:
                content = response.json()["choices"][0]["message"]["content"]
            except (ValueError, KeyError, IndexError, TypeError) as exc:
                raise InvalidInferenceResponse("The model server returned an invalid inference response.") from exc

            parsed = extract_json_output(str(content))
            if parsed is None:
                raise InvalidInferenceResponse("The model output did not contain the required OCR JSON.")
            try:
                confidence = float(parsed["confidence"])
            except (TypeError, ValueError, KeyError) as exc:
                raise InvalidInferenceResponse("The model returned an invalid confidence value.") from exc
            if not 0.0 <= confidence <= 1.0:
                raise InvalidInferenceResponse("The model returned confidence outside the 0 to 1 range.")

            return OCRResponse(
                word=remove_harakat(str(parsed["word"])),
                harakat=str(parsed["harakat"]),
                confidence=confidence,
                latency_sec=round(latency, 2),
            )
        finally:
            if processed_image is not None:
                processed_image.unlink(missing_ok=True)


def run_qari(image_path: str | Path) -> dict[str, Any]:
    """Compatibility function matching the validated reference implementation."""
    return QariService().run_qari(image_path).model_dump()
