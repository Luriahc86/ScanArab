# Skema Pydantic untuk hasil pengenalan teks Arab dari citra beserta
# bungkus respons standar yang dipakai endpoint /recognize.

from pydantic import BaseModel


class RecognizeResponseData(BaseModel):
    word_raw: str
    harakat: str
    translation: str
    part_of_speech: str
    phonetic_transliteration: str
    confidence_score: float
    source_cached: bool = False
    scan_id: int | None = None


class StandardResponse(BaseModel):
    status: str
    code: int
    message: str
    data: RecognizeResponseData
    meta: dict
