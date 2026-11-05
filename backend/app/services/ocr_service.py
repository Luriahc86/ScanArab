# HTTP client for QARI-OCR (POST /recognize). QARI_OCR_URL takes precedence over the
# legacy ML_SERVICE_URL compatibility route below; this backend never loads model weights.
#
# Klien ke service ML (OCR teks Arab). Model dibuat sendiri oleh tim ML dan berjalan
# sebagai server terpisah (butuh GPU); backend hanya meneruskan foto dan membaca hasilnya.
# Selama ML_SERVICE_URL kosong, layanan ini berjalan dalam mode tiruan (mock) yang
# mengembalikan kata acak dari kamus contoh, dan keadaan itu dilaporkan di /health.
#
# ============================ KONTRAK BACKEND <-> ML ============================
# [ML] Service ML wajib menyediakan 2 endpoint berikut.
#
#  1) POST {ML_SERVICE_URL}/predict
#     Request : multipart/form-data, field "image" = file citra JPEG hasil preprocessing
#               backend (orientasi EXIF ternormalisasi, resize rasio aspek terawat maks
#               IMAGE_MAX_DIMENSION px, teroptimasi). Service ML menerima input siap pakai.
#     Header  : "X-API-Key: <ML_API_KEY>" bila ML_API_KEY diisi (wajib dicek kalau service
#               ML bisa diakses dari internet, misal VPS GPU terpisah).
#     Respons 200 (JSON):
#       {
#         "harakat": "كِتَابٌ",          # WAJIB. Teks Arab lengkap dengan harakat.
#                                       #        String kosong "" = tidak ada teks Arab.
#         "confidence": 0.93,           # WAJIB. 0.0 - 1.0
#         "word_raw": "كتاب",           # opsional, tanpa harakat (kalau tidak ada,
#                                       #          backend membuang harakat sendiri)
#         "phonetic": "kitābun",        # opsional, transliterasi latin
#         "part_of_speech": "noun"      # opsional
#       }
#     Kalau gagal, balas status selain 200 (misal 500). Backend akan meneruskannya ke HP
#     sebagai 503 OCR_UNAVAILABLE. Jawaban lebih lama dari ML_TIMEOUT_SECONDS dianggap
#     gagal dan diteruskan sebagai 504 OCR_TIMEOUT.
#
#  2) GET {ML_SERVICE_URL}/health
#     Balas 200 bila model sudah dimuat dan siap. Dipakai GET /api/v1/health backend.
#
# [ML] Untuk mencoba tanpa backend:  curl -F "image=@foto.jpg" http://<host>:8001/predict
# [NEXT] Kalau model hanya mengenali satu kata per foto, kontrak ini cukup. Kalau nanti
#        bisa banyak kata sekaligus, ubah respons jadi list dan sesuaikan /recognize.
# ================================================================================

import random
import time
from typing import Any, Dict

import httpx
from loguru import logger

from app.core.config import settings
from app.core.errors import AppError
from app.utils.arabic_text import contains_harakat, strip_harakat

MOCK_WARNING = (
    "MODE TIRUAN AKTIF: ML_SERVICE_URL kosong, setiap scan mengembalikan kata acak dari "
    "kamus contoh. Hasil pengenalan TIDAK NYATA."
)

# Semua kata ini ada di seed_vocabulary.json, jadi hasil mock selalu punya terjemahan.
_MOCK_RESULTS = [
    {"harakat": "كِتَابٌ", "phonetic": "Kitābun"},
    {"harakat": "قَلَمٌ", "phonetic": "Qalamun"},
    {"harakat": "بَيْتٌ", "phonetic": "Baytun"},
    {"harakat": "مَاءٌ", "phonetic": "Mā'un"},
    {"harakat": "بَابٌ", "phonetic": "Bābun"},
]


class OcrService:
    @property
    def is_mock(self) -> bool:
        return not (settings.QARI_OCR_URL or settings.ML_SERVICE_URL)

    @property
    def uses_qari(self) -> bool:
        return bool(settings.QARI_OCR_URL)

    def _headers(self) -> dict[str, str]:
        return {"X-API-Key": settings.ML_API_KEY} if settings.ML_API_KEY else {}

    async def extract_text(self, image_bytes: bytes, filename: str, content_type: str) -> Dict[str, Any]:
        if self.is_mock:
            picked = random.choice(_MOCK_RESULTS)
            return self._normalize_legacy({**picked, "part_of_speech": "noun", "confidence": 0.95})

        service_url = settings.QARI_OCR_URL if self.uses_qari else settings.ML_SERVICE_URL
        endpoint = "/recognize" if self.uses_qari else "/predict"
        timeout_seconds = settings.QARI_OCR_TIMEOUT_SEC if self.uses_qari else settings.ML_TIMEOUT_SECONDS
        url = f"{service_url}{endpoint}"
        started_at = time.perf_counter()
        try:
            async with httpx.AsyncClient(timeout=timeout_seconds) as client:
                res = await client.post(
                    url,
                    files={"image": (filename, image_bytes, content_type)},
                    headers=self._headers(),
                )
        except httpx.TimeoutException:
            logger.error(f"Service OCR tidak menjawab dalam {timeout_seconds} detik")
            raise AppError("OCR_TIMEOUT")
        except httpx.HTTPError as e:
            logger.error(f"Service ML tidak bisa dihubungi ({type(e).__name__}): {e}")
            raise AppError("OCR_UNAVAILABLE")

        if res.status_code != 200:
            logger.error(f"Service ML membalas {res.status_code}: {res.text[:200]}")
            raise AppError("OCR_UNAVAILABLE")

        try:
            raw = res.json()
            if self.uses_qari:
                return self._normalize_qari(raw, time.perf_counter() - started_at)
            return self._normalize_legacy(raw)
        except (ValueError, TypeError, KeyError) as e:
            logger.error(f"Respons service ML tidak sesuai kontrak ({e}): {res.text[:200]}")
            raise AppError("OCR_UNAVAILABLE")

    @staticmethod
    def _normalize_qari(raw: Dict[str, Any], http_latency_sec: float) -> Dict[str, Any]:
        word = strip_harakat(str(raw["word"]).strip())
        harakat = str(raw.get("harakat") or "").strip()
        confidence = float(raw["confidence"])
        inferred_status = "vocalized" if contains_harakat(harakat) else "no_diacritics"
        harakat_status = raw.get("harakat_status") or inferred_status
        if harakat_status not in {"vocalized", "no_diacritics", "fallback_unvocalized"}:
            harakat_status = inferred_status
        if not 0.0 <= confidence <= 1.0:
            raise ValueError("confidence must be between 0 and 1")
        return {
            "harakat": harakat,
            "harakat_status": harakat_status,
            "word_raw": word,
            "phonetic": "",
            "part_of_speech": "",
            "confidence": confidence,
            "http_latency_sec": http_latency_sec,
            "inference_latency_sec": float(raw["latency_sec"]),
        }

    @staticmethod
    def _normalize_legacy(raw: Dict[str, Any]) -> Dict[str, Any]:
        harakat = str(raw["harakat"]).strip()
        return {
            "harakat": harakat,
            "harakat_status": "vocalized" if contains_harakat(harakat) else "no_diacritics",
            "word_raw": str(raw.get("word_raw") or strip_harakat(harakat)).strip(),
            "phonetic": raw.get("phonetic") or "",
            "part_of_speech": raw.get("part_of_speech") or "",
            "confidence": float(raw["confidence"]),
            "http_latency_sec": None,
            "inference_latency_sec": None,
        }

    async def check_health(self) -> str:
        """'mock', 'ready', atau 'unavailable'."""
        if self.is_mock:
            return "mock"
        try:
            async with httpx.AsyncClient(timeout=3.0) as client:
                service_url = settings.QARI_OCR_URL if self.uses_qari else settings.ML_SERVICE_URL
                health_endpoint = "/ready" if self.uses_qari else "/health"
                res = await client.get(f"{service_url}{health_endpoint}", headers=self._headers())
            return "ready" if res.status_code == 200 else "unavailable"
        except httpx.HTTPError:
            return "unavailable"


ocr_service = OcrService()
