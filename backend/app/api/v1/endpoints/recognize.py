# Endpoint utama pengenalan teks Arab dari citra. Alurnya: preprocessing citra,
# OCR, cek kamus vocab_cache sebelum memanggil terjemahan, lalu menyimpan hasilnya
# ke scan_history dan usage_stats bila klien mengirimkan session_id yang valid.

import time
from datetime import datetime
from typing import Optional

from fastapi import APIRouter, Depends, File, Form, HTTPException, Request, UploadFile, status
from loguru import logger
from sqlalchemy.orm import Session as DBSession

from app.core.config import settings
from app.core.database import get_db
from app.core.limiter import limiter
from app.crud import crud_history, crud_session, crud_stats, crud_vocabulary
from app.schemas.recognize import RecognizeResponseData, StandardResponse
from app.services.image_service import preprocess_image
from app.services.ocr_service import ocr_service
from app.services.translation_service import (
    TRANSLATION_UNAVAILABLE,
    translate_arabic_to_indonesian,
)

router = APIRouter()


@router.post("/recognize", response_model=StandardResponse)
@limiter.limit(settings.RATE_LIMIT_RECOGNIZE)
async def recognize_arabic_image(
    request: Request,
    image: UploadFile = File(...),
    session_id: Optional[str] = Form(None),
    enable_translation: bool = Form(True),
    db: DBSession = Depends(get_db)
):
    start_time = time.time()

    if not (image.content_type or "").startswith("image/"):
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Uploaded file must be an image."
        )

    device_session = None
    if session_id:
        device_session = crud_session.get_active_session(db, session_id)
        if device_session is None:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="Session tidak ditemukan atau sudah kedaluwarsa."
            )

    image_bytes = await image.read()
    try:
        processed_img = preprocess_image(image_bytes)
    except Exception as e:
        logger.warning(f"Preprocessing citra gagal ({len(image_bytes)} byte): {e}")
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=f"Image preprocessing failed: {str(e)}"
        )

    ocr_result = ocr_service.extract_text(processed_img)

    if not ocr_result.get("harakat"):
        logger.info("OCR tidak menemukan teks Arab pada citra yang dikirim")
        raise HTTPException(
            status_code=status.HTTP_422_UNPROCESSABLE_ENTITY,
            detail="No valid Arabic text detected in image."
        )

    harakat = ocr_result.get("harakat", "")
    word_raw = ocr_result.get("word_raw", "") or harakat
    phonetic = ocr_result.get("phonetic", "")
    part_of_speech = ocr_result.get("part_of_speech", "noun")
    confidence = float(ocr_result.get("confidence", 0.9))

    cached_vocab = crud_vocabulary.get_by_word(db, word_raw)
    source_cached = cached_vocab is not None
    is_new_word = False

    if source_cached:
        translation = cached_vocab.meaning
        phonetic = phonetic or (cached_vocab.phonetic or "")
        part_of_speech = cached_vocab.part_of_speech or part_of_speech
        crud_vocabulary.register_hit(db, cached_vocab)
    else:
        translation = ""
        if enable_translation:
            translation = await translate_arabic_to_indonesian(harakat)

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

    latency_ms = int((time.time() - start_time) * 1000)
    scan_id = None

    if device_session is not None:
        scan = crud_history.create_scan(
            db,
            session_id=device_session.session_id,
            word_id=cached_vocab.word_id if cached_vocab else None,
            confidence=confidence,
            latency_ms=latency_ms
        )
        crud_stats.record_scan(db, latency_ms=latency_ms, is_new_word=is_new_word)
        db.commit()
        scan_id = scan.id
    else:
        db.commit()

    logger.info(
        f"Scan selesai: kata={word_raw} cache={'hit' if source_cached else 'miss'} "
        f"baru={is_new_word} confidence={confidence} latency={latency_ms}ms "
        f"tersimpan={scan_id is not None}"
    )

    data = RecognizeResponseData(
        word_raw=word_raw,
        harakat=harakat,
        translation=translation,
        part_of_speech=part_of_speech,
        phonetic_transliteration=phonetic,
        confidence_score=confidence,
        source_cached=source_cached,
        scan_id=scan_id
    )

    return StandardResponse(
        status="success",
        code=200,
        message="Text recognized successfully",
        data=data,
        meta={
            "latency_ms": latency_ms,
            "session_id": session_id,
            "saved": scan_id is not None,
            "timestamp": datetime.utcnow().isoformat() + "Z"
        }
    )
