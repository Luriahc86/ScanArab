# Skema Pydantic bank soal admin (Pilihan Ganda dan Matching Gambar), termasuk ringkasan
# jumlah soal gabungan untuk target minimum dan batas maksimum.

from datetime import datetime
from typing import Literal, Optional

from pydantic import BaseModel, Field, field_validator, model_validator

from app.schemas.common import Page
from app.utils.arabic_text import contains_arabic

QuestionType = Literal["multiple_choice", "matching_image"]

MIN_QUESTIONS = 40
MAX_QUESTIONS = 200


def _require_arabic(value: Optional[str]) -> Optional[str]:
    if value is None:
        return value
    value = value.strip()
    if not contains_arabic(value):
        raise ValueError("Harus berisi tulisan Arab.")
    return value


class QuestionCreate(BaseModel):
    # [FE] Matching Gambar: buat soalnya dulu (tanpa gambar), lalu unggah gambar ke
    #      PUT /admin/questions/{id}/image memakai id dari respons ini. Kalau unggah gagal,
    #      ulangi unggah saja; jangan buat soal baru supaya tidak dobel.
    type: QuestionType
    arabic: str = Field(min_length=1, max_length=150, examples=["كِتَابٌ"])
    meaning: Optional[str] = Field(
        default=None, min_length=1, max_length=255,
        description="Wajib untuk multiple_choice (jawaban benar)", examples=["Buku"],
    )
    transliteration: Optional[str] = Field(default=None, max_length=150, examples=["Kitābun"])

    _arabic = field_validator("arabic")(_require_arabic)

    @model_validator(mode="after")
    def _meaning_for_multiple_choice(self):
        if self.type == "multiple_choice" and not (self.meaning or "").strip():
            raise ValueError("meaning wajib diisi untuk soal Pilihan Ganda.")
        return self


class QuestionUpdate(BaseModel):
    # [FE] Kirim hanya field yang diubah. Jenis soal tidak bisa diubah; gambar diganti
    #      lewat endpoint unggah, jadi edit teks tidak menghapus gambar lama.
    arabic: Optional[str] = Field(default=None, min_length=1, max_length=150)
    meaning: Optional[str] = Field(default=None, min_length=1, max_length=255)
    transliteration: Optional[str] = Field(default=None, max_length=150, description="\"\" = kosongkan")

    _arabic = field_validator("arabic")(_require_arabic)


class QuestionOut(BaseModel):
    id: int
    type: QuestionType
    arabic: str
    meaning: Optional[str]
    transliteration: Optional[str]
    image_url: Optional[str] = Field(description="URL lengkap gambar; null kalau belum diunggah")
    created_at: datetime
    updated_at: datetime


class QuestionBankSummary(BaseModel):
    total_questions: int = Field(description="Total gabungan kedua jenis di seluruh halaman")
    multiple_choice: int
    matching_image: int
    minimum_questions: int = MIN_QUESTIONS
    maximum_questions: int = MAX_QUESTIONS


class QuestionPage(Page[QuestionOut]):
    summary: QuestionBankSummary
