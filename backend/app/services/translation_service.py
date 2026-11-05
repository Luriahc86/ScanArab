# Layanan terjemahan Arab ke Indonesia. Mencoba kamus lokal lebih dulu, lalu model
# NLLB-200 di HuggingFace bila token tersedia, dan mengembalikan penanda khusus
# TRANSLATION_UNAVAILABLE bila keduanya gagal agar hasilnya tidak ikut di-cache.

import time
from dataclasses import dataclass

import httpx
from loguru import logger
from app.core.config import settings
from app.core.errors import AppError

TRANSLATION_UNAVAILABLE = "Terjemahan belum tersedia"


@dataclass(frozen=True)
class TranslationResult:
    translated_text: str
    http_latency_sec: float | None = None
    inference_latency_sec: float | None = None

# Fallback offline dictionary untuk kata-kata umum jika API eksternal offline
LOCAL_FALLBACK_DICT = {
    "كتاب": "buku",
    "كِتَابٌ": "buku",
    "قلم": "pena",
    "قَلَمٌ": "pena",
    "مدرسة": "sekolah",
    "مَدْرَسَةٌ": "sekolah",
    "باب": "pintu",
    "بَابٌ": "pintu",
    "بيت": "rumah",
    "بَيْتٌ": "rumah",
    "طالب": "murid / siswa",
    "طَالِبٌ": "murid / siswa",
    "مسجد": "masjid",
    "مَسْجِدٌ": "masjid",
}

async def _translate_via_local_nllb(text: str) -> TranslationResult:
    """Call the persistent local NLLB service without falling back to Hugging Face."""
    started_at = time.perf_counter()
    try:
        async with httpx.AsyncClient(timeout=settings.NLLB_TIMEOUT_SEC) as client:
            response = await client.post(
                f"{settings.NLLB_TRANSLATION_URL}/translate",
                json={"text": text, "src_lang": "arb_Arab", "tgt_lang": "ind_Latn"},
            )
    except httpx.TimeoutException as exc:
        logger.warning(f"NLLB lokal timeout setelah {settings.NLLB_TIMEOUT_SEC} detik")
        raise AppError("TRANSLATION_TIMEOUT") from exc
    except httpx.HTTPError as exc:
        logger.warning(f"NLLB lokal tidak dapat dihubungi: {type(exc).__name__}")
        raise AppError("TRANSLATION_UNAVAILABLE") from exc

    if response.status_code != 200:
        logger.warning(f"NLLB lokal membalas {response.status_code}: {response.text[:200]}")
        raise AppError("TRANSLATION_UNAVAILABLE")

    try:
        payload = response.json()
        translated_text = payload["translated_text"].strip()
        if not translated_text:
            raise ValueError("translated_text is blank")
        inference_latency_sec = float(payload["latency_sec"])
    except (KeyError, TypeError, ValueError) as exc:
        logger.warning(f"Respons NLLB lokal tidak sesuai kontrak: {response.text[:200]}")
        raise AppError("TRANSLATION_INVALID_RESPONSE") from exc

    return TranslationResult(
        translated_text=translated_text,
        http_latency_sec=time.perf_counter() - started_at,
        inference_latency_sec=inference_latency_sec,
    )


async def translate_arabic_to_indonesian_with_metadata(text: str) -> TranslationResult:
    """Translate Arabic text, preferring the configured local persistent NLLB service."""
    cleaned_key = text.strip()
    if not cleaned_key:
        return TranslationResult(TRANSLATION_UNAVAILABLE)

    if settings.NLLB_TRANSLATION_URL:
        return await _translate_via_local_nllb(cleaned_key)

    if cleaned_key in LOCAL_FALLBACK_DICT:
        return TranslationResult(LOCAL_FALLBACK_DICT[cleaned_key])

    # Legacy remote fallback is used only when no local NLLB URL is configured.
    if settings.HF_API_TOKEN:
        try:
            headers = {"Authorization": f"Bearer {settings.HF_API_TOKEN}"}
            payload = {
                "inputs": cleaned_key,
                "parameters": {"src_lang": "arb_Arab", "tgt_lang": "ind_Latn"},
            }
            async with httpx.AsyncClient(timeout=5.0) as client:
                res = await client.post(settings.NLLB_API_URL, headers=headers, json=payload)
            if res.status_code == 200:
                data = res.json()
                if isinstance(data, list) and data and data[0].get("translation_text", "").strip():
                    return TranslationResult(data[0]["translation_text"].strip())
            logger.warning(f"NLLB remote menolak permintaan dengan status {res.status_code}")
        except httpx.HTTPError as exc:
            logger.warning(f"Gagal menghubungi NLLB remote: {type(exc).__name__}")

    return TranslationResult(TRANSLATION_UNAVAILABLE)


async def translate_arabic_to_indonesian(text: str) -> str:
    """
    Menerjemahkan teks Arab ke Bahasa Indonesia menggunakan NLLB-200 / Fallback.
    """
    result = await translate_arabic_to_indonesian_with_metadata(text)
    if result.translated_text == TRANSLATION_UNAVAILABLE:
        logger.info(f"Tidak ada terjemahan untuk '{text.strip()}', kata ini tidak di-cache")
    return result.translated_text

