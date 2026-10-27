# Skema Pydantic untuk hasil pengenalan teks Arab dari foto (endpoint /recognize).
# Bungkus respons standarnya memakai ApiResponse di app/schemas/common.py.

from typing import Literal, Optional

from pydantic import BaseModel, Field


class RecognizeResponseData(BaseModel):
    word_raw: str = Field(description="Tulisan Arab tanpa harakat", examples=["كتاب"])
    harakat: str = Field(description="Tulisan Arab lengkap dengan harakat", examples=["كِتَابٌ"])
    translation: str = Field(description="Arti dalam bahasa Indonesia; \"\" kalau gagal", examples=["Buku"])
    part_of_speech: str = Field(examples=["noun"])
    phonetic_transliteration: str = Field(examples=["Kitābun"])
    confidence_score: float = Field(description="Tingkat keyakinan OCR 0.0 - 1.0", examples=[0.92])
    source_cached: bool = Field(default=False, description="true = arti diambil dari kamus server")
    scan_id: Optional[int] = Field(default=None, description="id riwayat; null kalau tidak disimpan")
    translation_status: Literal["translated", "disabled", "unavailable"] = Field(
        default="translated",
        description="Status tahap terjemahan. unavailable menghasilkan HTTP 207 dengan data OCR tetap tersedia.",
    )
    translation_error_code: Optional[str] = Field(
        default=None,
        description="Kode upstream bila OCR berhasil tetapi terjemahan tidak tersedia.",
    )
