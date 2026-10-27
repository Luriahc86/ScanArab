"""Typed, client-safe errors for the translation service."""

from __future__ import annotations


class TranslationServiceError(RuntimeError):
    status_code = 500
    error_code = "TRANSLATION_INTERNAL_ERROR"
    public_message = "Translation service encountered an unexpected error."

    def __init__(self, message: str | None = None) -> None:
        super().__init__(message or self.public_message)


class InvalidTranslationInput(TranslationServiceError):
    status_code = 422
    error_code = "INVALID_TRANSLATION_INPUT"
    public_message = "Translation input is invalid."


class MissingHuggingFaceToken(TranslationServiceError):
    status_code = 503
    error_code = "HF_TOKEN_NOT_CONFIGURED"
    public_message = "Translation provider is not configured."


class ProviderAuthenticationError(TranslationServiceError):
    status_code = 503
    error_code = "TRANSLATION_PROVIDER_AUTH_FAILED"
    public_message = "Translation provider authentication is unavailable."


class TranslationModelUnavailable(TranslationServiceError):
    status_code = 503
    error_code = "MODEL_UNAVAILABLE"
    public_message = "The configured translation model is unavailable from the provider."


class TranslationProviderUnavailable(TranslationServiceError):
    status_code = 503
    error_code = "TRANSLATION_PROVIDER_UNAVAILABLE"
    public_message = "Translation provider is unavailable."


class TranslationProviderTimeout(TranslationServiceError):
    status_code = 504
    error_code = "TRANSLATION_PROVIDER_TIMEOUT"
    public_message = "Translation provider timed out."


class TranslationRateLimited(TranslationServiceError):
    status_code = 429
    error_code = "TRANSLATION_RATE_LIMITED"
    public_message = "Translation provider rate limit was reached."


class InvalidProviderResponse(TranslationServiceError):
    status_code = 502
    error_code = "INVALID_PROVIDER_RESPONSE"
    public_message = "Translation provider returned an invalid response."


class LocalModelNotFound(TranslationServiceError):
    status_code = 503
    error_code = "LOCAL_MODEL_NOT_FOUND"
    public_message = "Local NLLB model files are not available. Download the configured model before starting local inference."


class LocalModelLoadFailed(TranslationServiceError):
    status_code = 503
    error_code = "LOCAL_MODEL_LOAD_FAILED"
    public_message = "Local NLLB model could not be loaded. Check the configured model files and runtime dependencies."


class LocalModelInferenceFailed(TranslationServiceError):
    status_code = 502
    error_code = "LOCAL_MODEL_INFERENCE_FAILED"
    public_message = "Local NLLB model could not complete translation."
