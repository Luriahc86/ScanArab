"""API request, response, readiness, and error contracts."""

from __future__ import annotations

from typing import Any

from pydantic import BaseModel, ConfigDict, Field, StrictStr, field_validator


ARABIC_LANGUAGE = "arb_Arab"
INDONESIAN_LANGUAGE = "ind_Latn"


class TranslateRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")

    text: StrictStr = Field(description="Arabic source text to translate.")
    src_lang: StrictStr = Field(default=ARABIC_LANGUAGE)
    tgt_lang: StrictStr = Field(default=INDONESIAN_LANGUAGE)

    @field_validator("text")
    @classmethod
    def reject_blank_text(cls, value: str) -> str:
        if not value.strip():
            raise ValueError("text must not be empty or whitespace only.")
        return value

    @field_validator("src_lang")
    @classmethod
    def validate_source_language(cls, value: str) -> str:
        if value != ARABIC_LANGUAGE:
            raise ValueError(f"src_lang must be {ARABIC_LANGUAGE!r} for this MVP.")
        return value

    @field_validator("tgt_lang")
    @classmethod
    def validate_target_language(cls, value: str) -> str:
        if value != INDONESIAN_LANGUAGE:
            raise ValueError(f"tgt_lang must be {INDONESIAN_LANGUAGE!r} for this MVP.")
        return value


class TranslationResponse(BaseModel):
    source_text: str
    translated_text: str
    src_lang: str
    tgt_lang: str
    model: str
    latency_sec: float


class ReadyResponse(BaseModel):
    status: str
    provider_status: str
    provider: str
    backend: str
    model: str
    endpoint_configured: bool
    model_loaded: bool
    device: str | None = None


class ErrorResponse(BaseModel):
    error_code: str
    message: str
    errors: list[dict[str, Any]] | None = None
