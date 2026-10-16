"""Environment-based configuration for the independent QARI-OCR service."""

from __future__ import annotations

from functools import lru_cache
from pathlib import Path

from pydantic_settings import BaseSettings, SettingsConfigDict


MODULE_DIR = Path(__file__).resolve().parent


class Settings(BaseSettings):
    """Runtime values. Relative model paths are resolved from this module directory."""

    qari_model_path: Path = Path("models/Qwen3-VL-4B-Instruct.Q4_K_M.gguf")
    qari_mmproj_path: Path = Path("models/Qwen3-VL-4B-Instruct.F16-mmproj.gguf")
    llama_server_bin: str = ""
    llama_server_url: str = "http://127.0.0.1:8081"

    api_host: str = "127.0.0.1"
    api_port: int = 8000
    qari_gpu_layers: int = 99
    qari_threads: int = 4
    qari_threads_batch: int = 4
    qari_parallel: int = 1
    qari_mmproj_offload: bool = False

    max_upload_mb: int = 5
    qari_inference_timeout_seconds: float = 300.0
    qari_ready_timeout_seconds: float = 3.0

    model_config = SettingsConfigDict(
        env_file=MODULE_DIR / ".env",
        env_file_encoding="utf-8",
        extra="ignore",
    )

    def model_path(self) -> Path:
        return self._resolve_path(self.qari_model_path)

    def mmproj_path(self) -> Path:
        return self._resolve_path(self.qari_mmproj_path)

    @staticmethod
    def _resolve_path(path: Path) -> Path:
        return path if path.is_absolute() else MODULE_DIR / path


@lru_cache
def get_settings() -> Settings:
    return Settings()
