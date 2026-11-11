# Endpoint utama pengenalan teks Arab dari foto. Alurnya: validasi foto, kirim ke service
# ML (OCR), cek kamus vocab_cache sebelum memanggil terjemahan, lalu menyimpan hasilnya
# ke scan_history dan usage_stats bila pengirimnya dikenali (login atau session_id tamu).
#
#   HP --foto--> backend --foto--> service ML --teks Arab--> backend --JSON--> HP
#
# [FE] Kirim multipart/form-data:
#        image               (wajib)  file JPG/PNG, maks MAX_UPLOAD_MB (bawaan 5 MB)
#        enable_translation  (opsional, bawaan true)
#        session_id          (khusus tamu; kalau login cukup header Authorization)
#      Set timeout HTTP di Android minimal 40 detik, karena OCR di GPU bisa makan waktu.
#      Error yang WAJIB ditangani agar layar Processing tidak berputar selamanya:
#        400 INVALID_IMAGE, 413 IMAGE_TOO_LARGE, 422 NO_ARABIC_TEXT (minta foto ulang),
#        503 OCR_UNAVAILABLE, 504 OCR_TIMEOUT (tawarkan coba lagi), 429 RATE_LIMITED.
#      meta.ocr_mode == "mock" artinya hasil masih tiruan; boleh tampilkan label kecil
#      "mode demo" supaya tester tidak bingung kenapa hasilnya selalu kata yang sama.
#      data.translation bisa "" kalau terjemahan gagal; data.scan_id null kalau tidak
#      tersimpan ke riwayat (tamu tanpa session_id).

import time

from fastapi import APIRouter, Depends, File, Form, Request, UploadFile
from fastapi.responses import JSONResponse
from fastapi.security import HTTPAuthorizationCredentials
from loguru import logger
from sqlalchemy.orm import Session as DBSession

from app.api.deps import SCOPE_ERRORS, bearer_scheme, resolve_scope
from app.core.config import settings
from app.core.database import get_db
from app.core.errors import AppError
from app.core.limiter import limiter
from app.crud import crud_history, crud_stats, crud_vocabulary
from app.schemas.common import ApiResponse, error_responses
from app.schemas.recognize import RecognizeResponseData
from app.services.image_service import is_valid_image, preprocess_image_for_ocr
from app.services.ocr_service import ocr_service
from app.services.translation_service import (
    TRANSLATION_UNAVAILABLE,
    translate_arabic_to_indonesian_with_metadata,
)
from app.utils.response import success_response
from app.utils.arabic_text import is_arabic_script_text

router = APIRouter()


@router.post(
    "/recognize",
    response_model=ApiResponse[RecognizeResponseData],
    summary="Scan foto: kenali teks Arab lalu terjemahkan",
    responses=error_responses(
        "INVALID_IMAGE", "IMAGE_TOO_LARGE", "NO_ARABIC_TEXT",
        "OCR_UNAVAILABLE", "OCR_TIMEOUT", "TRANSLATION_TIMEOUT",
        "TRANSLATION_INVALID_RESPONSE", "RATE_LIMITED", *SCOPE_ERRORS,
    ),
)
@limiter.limit(settings.RATE_LIMIT_RECOGNIZE)
async def recognize_arabic_image(
    request: Request,
    image: UploadFile = File(..., description="Foto JPG/PNG berisi tulisan Arab"),
    session_id: str | None = Form(None, description="Khusus mode tamu"),
    enable_translation: bool = Form(True),
    guest_mode: bool = Form(False, description="Scan tanpa menyimpan data ke database"),
    credentials: HTTPAuthorizationCredentials | None = Depends(bearer_scheme),
    db: DBSession = Depends(get_db)
):
    started_at = time.perf_counter()

    if guest_mode and (credentials is not None or session_id is not None):
        raise AppError("GUEST_AUTH_CONFLICT")
    scope = None if guest_mode else resolve_scope(db, credentials, session_id, required=False)

    if not (image.content_type or "").startswith("image/"):
        raise AppError("INVALID_IMAGE")

    image_bytes = await image.read()
    max_bytes = settings.MAX_UPLOAD_MB * 1024 * 1024
    if len(image_bytes) > max_bytes:
        raise AppError("IMAGE_TOO_LARGE", message=f"Ukuran gambar maksimal {settings.MAX_UPLOAD_MB} MB.")

    if not is_valid_image(image_bytes):
        logger.warning(f"File {len(image_bytes)} byte tidak bisa dibaca sebagai gambar")
        raise AppError("INVALID_IMAGE")

    # Image Preprocessing pada Sisi Server (Pillow & OpenCV)
    processed_image_bytes, img_meta = preprocess_image_for_ocr(
        image_bytes,
        max_dim=settings.IMAGE_MAX_DIMENSION,
        jpeg_quality=settings.IMAGE_JPEG_QUALITY,
        enhance_contrast=settings.IMAGE_ENHANCE_CONTRAST,
    )

    ocr_result = await ocr_service.extract_text(
        processed_image_bytes, image.filename or "scan.jpg", img_meta["content_type"]
    )

    harakat = ocr_result["harakat"]
    harakat_status = ocr_result.get("harakat_status", "no_diacritics")
    word_raw = ocr_result["word_raw"]
    if not is_arabic_script_text(word_raw or harakat):
        logger.info("OCR tidak menemukan teks Arab yang valid pada citra yang dikirim")
        raise AppError("NO_ARABIC_TEXT")

    word_raw = word_raw or harakat
    phonetic = ocr_result["phonetic"]
    part_of_speech = ocr_result["part_of_speech"] or "noun"
    confidence = ocr_result["confidence"]

    # Explicit guest mode is stateless: do not read or write the shared cache,
    # create history or stats, or log the recognized text.
    if guest_mode:
        translation = ""
        translation_status = "disabled"
        translation_error_code = None
        if enable_translation:
            try:
                translated = await translate_arabic_to_indonesian_with_metadata(word_raw)
                translation = translated.translated_text
                translation_status = "translated" if translation and translation != TRANSLATION_UNAVAILABLE else "unavailable"
            except AppError as error:
                if error.error_code not in {"TRANSLATION_UNAVAILABLE", "TRANSLATION_TIMEOUT", "TRANSLATION_INVALID_RESPONSE"}:
                    raise
                translation_status = "unavailable"
                translation_error_code = error.error_code
        data = RecognizeResponseData(
            word_raw=word_raw, harakat=harakat, harakat_status=harakat_status,
            translation=translation if translation_status == "translated" else "",
            part_of_speech=part_of_speech, phonetic_transliteration=phonetic,
            confidence_score=confidence, source_cached=False, scan_id=None,
            translation_status=translation_status, translation_error_code=translation_error_code,
        )
        response = success_response(
            "Teks berhasil dikenali" if translation_status != "unavailable" else "Teks dikenali, tetapi terjemahan belum tersedia",
            data.model_dump(), meta={"saved": False, "guest_mode": True, "ocr_mode": "mock" if ocr_service.is_mock else "ml"},
        )
        if translation_status == "unavailable":
            response["status"] = "partial_success"
            response["code"] = 207
            return JSONResponse(status_code=207, content=response)
        return response

    cached_vocab = crud_vocabulary.get_by_word(db, word_raw)
    source_cached = cached_vocab is not None
    is_new_word = False
    translation_status = "disabled" if not enable_translation else "translated"
    translation_input_variant = "disabled" if not enable_translation else "word_raw"
    translation_error_code = None
    translation_http_latency_sec = None
    translation_inference_latency_sec = None

    if source_cached:
        translation = cached_vocab.meaning
        translation_status = "translated"
        translation_input_variant = "vocabulary_cache"
        phonetic = phonetic or (cached_vocab.phonetic or "")
        part_of_speech = cached_vocab.part_of_speech or part_of_speech
        crud_vocabulary.register_hit(db, cached_vocab)
    else:
        translation = ""
        if enable_translation:
            try:
                translation_result = await translate_arabic_to_indonesian_with_metadata(word_raw)
                translation = translation_result.translated_text
                translation_http_latency_sec = translation_result.http_latency_sec
                translation_inference_latency_sec = translation_result.inference_latency_sec
            except AppError as error:
                if error.error_code not in {
                    "TRANSLATION_UNAVAILABLE",
                    "TRANSLATION_TIMEOUT",
                    "TRANSLATION_INVALID_RESPONSE",
                }:
                    raise
                translation_status = "unavailable"
                translation_error_code = error.error_code

        if translation and translation != TRANSLATION_UNAVAILABLE:
            cached_vocab = crud_vocabulary.create_word(
                db,
                word=word_raw,
                harakat_text=harakat,
                meaning=translation,
                phonetic=phonetic,
                part_of_speech=part_of_speech
            )
            is_new_word = True
        else:
            # [NEXT] Kata tanpa terjemahan tidak masuk kamus, sehingga riwayatnya tersimpan
            #        dengan vocab = null. Kalau perlu tetap tampil di riwayat, scan_history
            #        butuh kolom word_raw/harakat sendiri.
            translation = ""
            if enable_translation and translation_status == "translated":
                translation_status = "unavailable"
                translation_error_code = "TRANSLATION_UNAVAILABLE"

    total_latency_sec = time.perf_counter() - started_at
    latency_ms = int(total_latency_sec * 1000)
    upstream_http_sec = sum(
        value for value in (
            ocr_result.get("http_latency_sec"),
            translation_http_latency_sec,
        ) if value is not None
    )
    scan_id = None

    if scope is not None:
        scan = crud_history.create_scan(
            db,
            session_id=scope.session.session_id,
            word_id=cached_vocab.word_id if cached_vocab else None,
            confidence=confidence,
            latency_ms=latency_ms
        )
        crud_stats.record_scan(db, latency_ms=latency_ms, is_new_word=is_new_word)
        scan_id = scan.id
    db.commit()

    logger.info(
        f"Scan selesai: kata={word_raw} cache={'hit' if source_cached else 'miss'} "
        f"baru={is_new_word} confidence={confidence} latency={latency_ms}ms "
        f"tersimpan={scan_id is not None} mode={'mock' if ocr_service.is_mock else 'ml'}"
    )

    data = RecognizeResponseData(
        word_raw=word_raw,
        harakat=harakat,
        harakat_status=harakat_status,
        translation=translation,
        part_of_speech=part_of_speech,
        phonetic_transliteration=phonetic,
        confidence_score=confidence,
        source_cached=source_cached,
        scan_id=scan_id,
        translation_status=translation_status,
        translation_error_code=translation_error_code,
    )

    response = success_response(
        "Teks berhasil dikenali" if translation_status != "unavailable"
        else "Teks berhasil dikenali, tetapi terjemahan belum tersedia",
        data.model_dump(),
        meta={
            "latency_ms": latency_ms,
            "latency": {
                "backend_end_to_end_sec": round(total_latency_sec, 6),
                "backend_processing_sec": round(max(total_latency_sec - upstream_http_sec, 0.0), 6),
                "ocr_http_sec": ocr_result.get("http_latency_sec"),
                "ocr_inference_sec": ocr_result.get("inference_latency_sec"),
                "translation_http_sec": translation_http_latency_sec,
                "translation_inference_sec": translation_inference_latency_sec,
            },
            "saved": scan_id is not None,
            "ocr_mode": "mock" if ocr_service.is_mock else "ml",
            "translation_input_variant": translation_input_variant,
            "image_dimensions": list(img_meta["processed_dimensions"]),
            "image_bytes_saved": img_meta["bytes_saved"],
        }
    )
    if translation_status == "unavailable":
        # OCR is usable even when its downstream translation service is not. The 207
        # response makes that partial result explicit instead of silently returning "".
        response["status"] = "partial_success"
        response["code"] = 207
        return JSONResponse(status_code=207, content=response)
    return response
