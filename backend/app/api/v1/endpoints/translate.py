import time
from datetime import datetime
from fastapi import APIRouter
from pydantic import BaseModel
from app.services.translation_service import translate_arabic_to_indonesian

router = APIRouter()

class TranslateRequest(BaseModel):
    text: str
    src_lang: str = "arb_Arab"
    tgt_lang: str = "ind_Latn"

@router.post("/translate")
async def translate_text(payload: TranslateRequest):
    start_time = time.time()
    translated = await translate_arabic_to_indonesian(payload.text)
    latency_ms = int((time.time() - start_time) * 1000)

    return {
        "status": "success",
        "code": 200,
        "message": "Translation generated",
        "data": {
            "original_text": payload.text,
            "translated_text": translated,
            "src_lang": payload.src_lang,
            "tgt_lang": payload.tgt_lang,
            "confidence": 0.95
        },
        "meta": {
            "latency_ms": latency_ms,
            "timestamp": datetime.utcnow().isoformat() + "Z"
        }
    }

