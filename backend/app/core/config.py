# Konfigurasi terpusat aplikasi. Seluruh nilai sensitif wajib datang dari environment
# variable atau file .env; tidak ada kredensial maupun kunci yang ditulis di dalam kode.

import os
import secrets

from pydantic_settings import BaseSettings

MISSING_DATABASE_URL = (
    "DATABASE_URL belum diisi. Salin backend/.env.example menjadi backend/.env, "
    "lalu isi alamat database beserta user dan passwordnya."
)

class Settings(BaseSettings):
    PROJECT_NAME: str = "MufradatAR Backend"
    API_V1_STR: str = "/api/v1"

    # OCR Model config
    MODEL_PATH: str = os.getenv("MODEL_PATH", "models/Qari-OCR-v0.3-VL-2B-Instruct-Q2_K.gguf")
    MODEL_THREADS: int = int(os.getenv("MODEL_THREADS", "4"))
    MODEL_CONTEXT_SIZE: int = int(os.getenv("MODEL_CONTEXT_SIZE", "2048"))

    # Translation
    HF_API_TOKEN: str = os.getenv("HF_API_TOKEN", "")
    NLLB_API_URL: str = "https://api-inference.huggingface.co/models/facebook/nllb-200-distilled-600M"

    # Database
    DATABASE_URL: str = os.getenv("DATABASE_URL", "")

    # Security
    SECRET_KEY: str = os.getenv("SECRET_KEY", "")
    SECRET_KEY_IS_EPHEMERAL: bool = False
    ALGORITHM: str = "HS256"
    ACCESS_TOKEN_EXPIRE_MINUTES: int = int(os.getenv("ACCESS_TOKEN_EXPIRE_MINUTES", "10080"))
    RESET_TOKEN_EXPIRE_MINUTES: int = int(os.getenv("RESET_TOKEN_EXPIRE_MINUTES", "30"))
    SESSION_EXPIRE_DAYS: int = int(os.getenv("SESSION_EXPIRE_DAYS", "30"))
    RESET_TOKEN_IN_RESPONSE: bool = os.getenv("RESET_TOKEN_IN_RESPONSE", "false").lower() == "true"

    # Rate limiting
    RATE_LIMIT_ENABLED: bool = os.getenv("RATE_LIMIT_ENABLED", "true").lower() == "true"
    RATE_LIMIT_LOGIN: str = os.getenv("RATE_LIMIT_LOGIN", "10/minute")
    RATE_LIMIT_REGISTER: str = os.getenv("RATE_LIMIT_REGISTER", "5/minute")
    RATE_LIMIT_FORGOT_PASSWORD: str = os.getenv("RATE_LIMIT_FORGOT_PASSWORD", "3/minute")
    RATE_LIMIT_RESET_PASSWORD: str = os.getenv("RATE_LIMIT_RESET_PASSWORD", "5/minute")
    RATE_LIMIT_RECOGNIZE: str = os.getenv("RATE_LIMIT_RECOGNIZE", "20/minute")

    # Logging
    LOG_LEVEL: str = os.getenv("LOG_LEVEL", "INFO").upper()
    LOG_FILE: str = os.getenv("LOG_FILE", "logs/app.log")
    LOG_ROTATION: str = os.getenv("LOG_ROTATION", "00:00")
    LOG_RETENTION: str = os.getenv("LOG_RETENTION", "14 days")

    # CORS
    BACKEND_CORS_ORIGINS: list[str] = ["*"]

    class Config:
        case_sensitive = True
        env_file = ".env"
        extra = "ignore"

settings = Settings()

if not settings.DATABASE_URL:
    raise RuntimeError(MISSING_DATABASE_URL)

if not settings.SECRET_KEY:
    settings.SECRET_KEY = secrets.token_urlsafe(48)
    settings.SECRET_KEY_IS_EPHEMERAL = True
