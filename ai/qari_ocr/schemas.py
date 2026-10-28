"""HTTP response models for QARI-OCR."""

from typing import Literal

from pydantic import BaseModel, Field, field_validator


class OCRResponse(BaseModel):
    word: str
    harakat: str
    harakat_status: Literal["vocalized", "no_diacritics", "fallback_unvocalized"] = "no_diacritics"
    confidence: float = Field(ge=0.0, le=1.0)
    latency_sec: float = Field(ge=0.0)

    @field_validator("word", "harakat")
    @classmethod
    def strip_text(cls, value: str) -> str:
        return value.strip()


class ReadyResponse(BaseModel):
    status: str
    model_server: str


class PredictCompatibilityResponse(BaseModel):
    """Existing backend contract; kept separate from the public QARI response."""

    harakat: str
    confidence: float = Field(ge=0.0, le=1.0)
    word_raw: str
