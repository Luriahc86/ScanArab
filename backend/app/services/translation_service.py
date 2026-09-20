# Layanan terjemahan Arab ke Indonesia. Mencoba kamus lokal lebih dulu, lalu model
# NLLB-200 di HuggingFace bila token tersedia, dan mengembalikan penanda khusus
# TRANSLATION_UNAVAILABLE bila keduanya gagal agar hasilnya tidak ikut di-cache.

import httpx
from typing import Optional
from loguru import logger
from app.core.config import settings

TRANSLATION_UNAVAILABLE = "Terjemahan belum tersedia"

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

async def translate_arabic_to_indonesian(text: str) -> str:
    """
    Menerjemahkan teks Arab ke Bahasa Indonesia menggunakan NLLB-200 / Fallback.
    """
    # Cek kamus lokal terlebih dahulu
    cleaned_key = text.strip()
    if cleaned_key in LOCAL_FALLBACK_DICT:
        return LOCAL_FALLBACK_DICT[cleaned_key]

    # Coba via HuggingFace NLLB-200 jika API token tersedia
    if settings.HF_API_TOKEN:
        try:
            headers = {"Authorization": f"Bearer {settings.HF_API_TOKEN}"}
            payload = {
                "inputs": text,
                "parameters": {
                    "src_lang": "arb_Arab",
                    "tgt_lang": "ind_Latn"
                }
            }
            async with httpx.AsyncClient(timeout=5.0) as client:
                res = await client.post(settings.NLLB_API_URL, headers=headers, json=payload)
                if res.status_code == 200:
                    data = res.json()
                    if isinstance(data, list) and len(data) > 0:
                        return data[0].get("translation_text", "").strip()

                logger.warning(f"NLLB menolak permintaan dengan status {res.status_code}: {res.text[:200]}")
        except Exception as e:
            logger.warning(f"Gagal menghubungi NLLB ({type(e).__name__}): {e}")
    else:
        logger.debug("HF_API_TOKEN kosong, terjemahan hanya mengandalkan kamus lokal")

    result = LOCAL_FALLBACK_DICT.get(cleaned_key, TRANSLATION_UNAVAILABLE)

    if result == TRANSLATION_UNAVAILABLE:
        logger.info(f"Tidak ada terjemahan untuk '{cleaned_key}', kata ini tidak di-cache")

    return result

