"""Reusable Hugging Face InferenceClient adapter for NLLB-200."""

from __future__ import annotations

import time
from collections.abc import Callable
from typing import Any

try:
    from huggingface_hub import InferenceClient
    from huggingface_hub.utils import HfHubHTTPError, InferenceTimeoutError
except ImportError:  # Allows clear configuration errors before dependencies are installed.
    InferenceClient = None  # type: ignore[assignment,misc]
    HfHubHTTPError = None  # type: ignore[assignment,misc]
    InferenceTimeoutError = None  # type: ignore[assignment,misc]

from config import Settings
from exceptions import (
    InvalidProviderResponse,
    MissingHuggingFaceToken,
    ProviderAuthenticationError,
    TranslationModelUnavailable,
    TranslationProviderTimeout,
    TranslationProviderUnavailable,
    TranslationRateLimited,
)


class HuggingFaceTranslationClient:
    """A lazily created, reusable synchronous SDK client with bounded transient retries."""

    def __init__(
        self,
        settings: Settings,
        client_factory: Callable[..., Any] | None = None,
        sleep: Callable[[float], None] = time.sleep,
    ) -> None:
        self._settings = settings
        self._client_factory = client_factory
        self._sleep = sleep
        self._client: Any | None = None

    @property
    def model_reference(self) -> str:
        return self._settings.nllb_endpoint_url or self._settings.nllb_model_id

    def _build_client(self) -> Any:
        if not self._settings.has_hf_token:
            raise MissingHuggingFaceToken()
        factory = self._client_factory or InferenceClient
        if factory is None:
            raise TranslationProviderUnavailable("huggingface_hub is not installed.")

        client_kwargs: dict[str, Any] = {
            "model": self.model_reference,
            "token": self._settings.hf_token.get_secret_value(),
            "timeout": self._settings.nllb_timeout_sec,
        }
        # A dedicated endpoint URL is the model reference; provider routing is not used there.
        if not self._settings.nllb_endpoint_url:
            client_kwargs["provider"] = self._settings.hf_provider
        return factory(**client_kwargs)

    def _get_client(self) -> Any:
        if self._client is None:
            self._client = self._build_client()
        return self._client

    @staticmethod
    def _status_code(error: Exception) -> int | None:
        response = getattr(error, "response", None)
        status_code = getattr(response, "status_code", None)
        return status_code if isinstance(status_code, int) else None

    def _map_provider_error(self, error: Exception):
        if InferenceTimeoutError is not None and isinstance(error, InferenceTimeoutError):
            return TranslationProviderTimeout()

        status_code = self._status_code(error)
        if status_code in (401, 403):
            return ProviderAuthenticationError()
        if status_code == 429:
            return TranslationRateLimited()
        if status_code in (404, 422):
            return TranslationModelUnavailable()
        if status_code == 408:
            return TranslationProviderTimeout()
        if status_code is not None and status_code >= 500:
            return TranslationProviderUnavailable()
        if HfHubHTTPError is not None and isinstance(error, HfHubHTTPError):
            return TranslationProviderUnavailable()
        if isinstance(error, (ConnectionError, OSError, TimeoutError)):
            return TranslationProviderUnavailable()
        return TranslationProviderUnavailable()

    @staticmethod
    def _extract_translation(result: Any) -> str:
        if isinstance(result, dict):
            translated_text = result.get("translation_text")
        else:
            translated_text = getattr(result, "translation_text", None)
        if not isinstance(translated_text, str) or not translated_text.strip():
            raise InvalidProviderResponse()
        return translated_text

    def translate(self, text: str, src_lang: str, tgt_lang: str) -> str:
        """Call the official SDK, retrying only timeout/unavailability failures."""
        attempts = self._settings.nllb_max_retries + 1
        for attempt in range(attempts):
            try:
                result = self._get_client().translation(
                    text,
                    model=self.model_reference,
                    src_lang=src_lang,
                    tgt_lang=tgt_lang,
                )
                return self._extract_translation(result)
            except (MissingHuggingFaceToken, InvalidProviderResponse):
                raise
            except Exception as error:
                mapped = self._map_provider_error(error)
                retryable = isinstance(mapped, (TranslationProviderTimeout, TranslationProviderUnavailable))
                if retryable and attempt < attempts - 1:
                    self._sleep(self._settings.nllb_retry_backoff_sec * (2**attempt))
                    continue
                raise mapped from error

        raise TranslationProviderUnavailable()
