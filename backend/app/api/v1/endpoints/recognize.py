import time
from datetime import datetime
from fastapi import APIRouter, UploadFile, File, Form, HTTPException
from pydantic import BaseModel
from typing import Optional
from app.services.image_service import preprocess_image
from app.services.ocr_service import ocr_service
from app.services.translation_service import translate_arabic_to_indonesian

router = APIRouter()

class RecognizeResponseData(BaseModel):
    word_raw: str
    harakat: str
    translation: str
    part_of_speech: str
    phonetic_transliteration: str
    confidence_score: float
    source_cached: bool = False

class StandardResponse(BaseModel):
    status: str
    code: int
    message: str
    data: RecognizeResponseData
    meta: dict

@router.post("/recognize", response_model=StandardResponse)
async def recognize_arabic_image(
    image: UploadFile = File(...),
    session_id: Optional[str] = Form(None),
    enable_translation: bool = Form(True)
):
    start_time = time.time()

    if not image.content_type.startswith("image/"):
        raise HTTPException(status_code=400, detail="Uploaded file must be an image.")

    image_bytes = await image.read()
    try:
        processed_img = preprocess_image(image_bytes)
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"Image preprocessing failed: {str(e)}")

    ocr_result = ocr_service.extract_text(processed_img)

    if not ocr_result.get("harakat"):
        raise HTTPException(status_code=422, detail="No valid Arabic text detected in image.")

    harakat = ocr_result.get("harakat", "")
    word_raw = ocr_result.get("word_raw", "")

    # Terjemahan
    translation = ""
    if enable_translation and harakat:
        translation = await translate_arabic_to_indonesian(harakat)

    latency_ms = int((time.time() - start_time) * 1000)

    data = RecognizeResponseData(
        word_raw=word_raw,
        harakat=harakat,
        translation=translation,
        part_of_speech=ocr_result.get("part_of_speech", "noun"),
        phonetic_transliteration=ocr_result.get("phonetic", ""),
        confidence_score=ocr_result.get("confidence", 0.9),
        source_cached=False
    )

    return StandardResponse(
        status="success",
        code=200,
        message="Text recognized successfully",
        data=data,
        meta={
            "latency_ms": latency_ms,
            "session_id": session_id,
            "timestamp": datetime.utcnow().isoformat() + "Z"
        }
    )

