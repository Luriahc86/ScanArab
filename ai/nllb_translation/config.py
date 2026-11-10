"""Environment-based configuration for the independent NLLB translation service."""

from __future__ import annotations

from functools import lru_cache
from pathlib import Path

from pydantic import Field, SecretStr, field_validator
from pydantic_settings import BaseSettings, SettingsConfigDict


MODULE_DIR = Path(__file__).resolve().parent


class Settings(BaseSettings):
    """Runtime configuration. Secrets are never represented in logs or responses."""

    hf_token: SecretStr = SecretStr("")
    hf_provider: str = "hf-inference"
    nllb_backend: str = "hf"
    nllb_model_id: str = "facebook/nllb-200-distilled-600M"
    nllb_model_path: str = "models/nllb-200-distilled-600M"
    nllb_device: str = "cpu"
    nllb_cpu_threads: int = Field(default=0, ge=0, le=128)
    nllb_max_new_tokens: int = Field(default=32, ge=1, le=256)
    nllb_endpoint_url: str = ""
    nllb_src_lang: str = "arb_Arab"
    nllb_tgt_lang: str = "ind_Latn"
    nllb_api_host: str = "127.0.0.1"
    nllb_api_port: int = 8002
    nllb_timeout_sec: float = Field(default=60.0, gt=0, le=300)
    nllb_max_retries: int = Field(default=2, ge=0, le=5)
    nllb_retry_backoff_sec: float = Field(default=0.5, gt=0, le=30)
    nllb_max_input_chars: int = Field(default=1000, ge=1, le=10000)

    model_config = SettingsConfigDict(
        env_file=MODULE_DIR / ".env",
        env_file_encoding="utf-8",
        case_sensitive=False,
        extra="ignore",
    )

    @field_validator("nllb_endpoint_url")
    @classmethod
    def validate_endpoint_url(cls, value: str) -> str:
        value = value.strip()
        if value and not value.startswith(("https://", "http://")):
            raise ValueError("NLLB_ENDPOINT_URL must be an HTTP(S) URL when configured.")
        return value.rstrip("/")

    @field_validator("nllb_backend")
    @classmethod
    def validate_backend(cls, value: str) -> str:
        backend = value.strip().lower()
        if backend not in {"hf", "local"}:
            raise ValueError("NLLB_BACKEND must be either 'hf' or 'local'.")
        return backend

    @field_validator("nllb_device")
    @classmethod
    def validate_device(cls, value: str) -> str:
        device = value.strip().lower()
        if not device:
            raise ValueError("NLLB_DEVICE must not be empty.")
        return device

    @property
    def has_hf_token(self) -> bool:
        return bool(self.hf_token.get_secret_value().strip())

    @property
    def resolved_model_path(self) -> Path:
        """Return an absolute model directory without touching global HF caches."""
        candidate = Path(self.nllb_model_path).expanduser()
        return candidate if candidate.is_absolute() else (MODULE_DIR / candidate).resolve()


@lru_cache
def get_settings() -> Settings:
    return Settings()
