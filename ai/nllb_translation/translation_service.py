"""Translation business rules independent of FastAPI and Hugging Face SDK details."""

from __future__ import annotations

import time
from dataclasses import dataclass

from config import Settings
from exceptions import InvalidTranslationInput, TranslationServiceError
from translation_backends import (
    HuggingFaceTranslationBackend,
    TranslationBackend,
    build_translation_backend,
)


@dataclass(frozen=True)
class TranslationResult:
    source_text: str
    translated_text: str
    src_lang: str
    tgt_lang: str
    model: str
    latency_sec: float


class TranslationService:
    def __init__(
        self,
        settings: Settings,
        backend: TranslationBackend | None = None,
        client: object | None = None,
    ) -> None:
        if backend is not None and client is not None:
            raise ValueError("Provide either backend or legacy HF client, not both.")
        self._settings = settings
        self._backend = backend or (
            HuggingFaceTranslationBackend(settings, client=client)
            if client is not None
            else build_translation_backend(settings)
        )
        self._startup_error: TranslationServiceError | None = None

    def startup(self) -> None:
        """Initialize the selected backend once without making app startup unavailable."""
        try:
            self._backend.initialize()
        except TranslationServiceError as error:
            self._startup_error = error

    def shutdown(self) -> None:
        self._backend.shutdown()

    def readiness(self) -> dict[str, str | bool | None]:
        """Report local loading state or remote configuration without invoking inference."""
        if self._startup_error is not None:
            raise self._startup_error
        return self._backend.readiness()

    def translate(self, text: str, src_lang: str, tgt_lang: str) -> TranslationResult:
        if len(text) > self._settings.nllb_max_input_chars:
            raise InvalidTranslationInput("Input exceeds the configured maximum length.")
        if src_lang != self._settings.nllb_src_lang or tgt_lang != self._settings.nllb_tgt_lang:
            raise InvalidTranslationInput("Only the configured Arabic-to-Indonesian language direction is supported.")

        if self._startup_error is not None:
            raise self._startup_error

        started = time.perf_counter()
        translated_text = self._backend.translate(text, src_lang, tgt_lang)
        return TranslationResult(
            source_text=text,
            translated_text=translated_text,
            src_lang=src_lang,
            tgt_lang=tgt_lang,
            model=self._settings.nllb_model_id,
            latency_sec=round(time.perf_counter() - started, 4),
        )
