"""Explicit selection between persistent local and Hugging Face translation backends."""

from __future__ import annotations

from typing import Any, Protocol

from config import Settings
from exceptions import MissingHuggingFaceToken
from hf_client import HuggingFaceTranslationClient
from local_client import LocalNLLBTranslationClient


class TranslationBackend(Protocol):
    backend_name: str

    def initialize(self) -> None: ...

    def readiness(self) -> dict[str, str | bool | None]: ...

    def translate(self, text: str, src_lang: str, tgt_lang: str) -> str: ...

    def shutdown(self) -> None: ...


class HuggingFaceTranslationBackend:
    """Thin lifecycle wrapper that preserves the existing Hugging Face SDK adapter."""

    backend_name = "hf"

    def __init__(self, settings: Settings, client: Any | None = None) -> None:
        self._settings = settings
        self._client = client or HuggingFaceTranslationClient(settings)

    def initialize(self) -> None:
        # The SDK client itself remains lazy; startup must not issue a remote inference request.
        return None

    def readiness(self) -> dict[str, str | bool | None]:
        if not self._settings.has_hf_token:
            raise MissingHuggingFaceToken()
        return {
            "status": "configured",
            "provider_status": "not_verified",
            "provider": self._settings.hf_provider,
            "backend": self.backend_name,
            "model": self._settings.nllb_model_id,
            "endpoint_configured": bool(self._settings.nllb_endpoint_url),
            "model_loaded": False,
            "device": None,
        }

    def translate(self, text: str, src_lang: str, tgt_lang: str) -> str:
        return self._client.translate(text, src_lang, tgt_lang)

    def shutdown(self) -> None:
        return None


def build_translation_backend(settings: Settings, hf_client: Any | None = None) -> TranslationBackend:
    """Choose exactly one configured backend; no automatic fallback is ever performed."""
    if settings.nllb_backend == "local":
        return LocalNLLBTranslationClient(settings)
    return HuggingFaceTranslationBackend(settings, client=hf_client)
