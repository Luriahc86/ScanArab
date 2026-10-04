# Endpoint terjemahan teks Arab ke Indonesia secara langsung (tanpa foto). Kamus
# vocab_cache dicek lebih dulu; kalau belum ada, baru memanggil layanan terjemahan.
#
# [FE] Kalau dapat 503 TRANSLATION_UNAVAILABLE, tampilkan message-nya; jangan anggap
#      teks "Terjemahan belum tersedia" sebagai hasil terjemahan.

from typing import Literal

from fastapi import APIRouter, Depends, Request
from pydantic import BaseModel, Field
from sqlalchemy.orm import Session as DBSession

from app.core.config import settings
from app.core.database import get_db
from app.core.errors import AppError
from app.core.limiter import limiter
from app.crud import crud_vocabulary
from app.schemas.common import ApiResponse, error_responses
from app.services.translation_service import (
    TRANSLATION_UNAVAILABLE,
    translate_arabic_to_indonesian,
)
from app.utils.arabic_text import strip_harakat
from app.utils.response import success_response

router = APIRouter()


class TranslateRequest(BaseModel):
    text: str = Field(min_length=1, max_length=500, examples=["كِتَابٌ"])


class TranslateOut(BaseModel):
    original_text: str
    translated_text: str
    source: Literal["dictionary", "service"] = Field(
        description="dictionary = dari kamus server, service = dari layanan terjemahan"
    )


@router.post(
    "/translate",
    response_model=ApiResponse[TranslateOut],
    summary="Terjemahkan teks Arab ke Indonesia",
    responses=error_responses("TRANSLATION_UNAVAILABLE", "RATE_LIMITED"),
)
@limiter.limit(settings.RATE_LIMIT_TRANSLATE)
async def translate_text(request: Request, payload: TranslateRequest, db: DBSession = Depends(get_db)):
    text = payload.text.strip()

    cached = crud_vocabulary.get_by_word(db, strip_harakat(text))
    if cached is not None:
        data = TranslateOut(original_text=text, translated_text=cached.meaning, source="dictionary")
        return success_response("Terjemahan ditemukan", data.model_dump())

    translated = await translate_arabic_to_indonesian(text)
    if not translated or translated == TRANSLATION_UNAVAILABLE:
        raise AppError("TRANSLATION_UNAVAILABLE")

    data = TranslateOut(original_text=text, translated_text=translated, source="service")
    return success_response("Terjemahan berhasil", data.model_dump())
