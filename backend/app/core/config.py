# Konfigurasi terpusat aplikasi. Nilai dibaca dari environment variable atau file .env,
# mencakup pengaturan model OCR, layanan terjemahan, koneksi database, dan keamanan token.

import os
from pydantic_settings import BaseSettings

DEV_SECRET_KEY = "dev-secret-key-change-me-in-production"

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
    DATABASE_URL: str = os.getenv(
        "DATABASE_URL",
        "postgresql://postgres:postgres@localhost:5432/mufradatar_db"
    )

    # Security
    SECRET_KEY: str = os.getenv("SECRET_KEY", DEV_SECRET_KEY)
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

    # CORS
    BACKEND_CORS_ORIGINS: list[str] = ["*"]

    class Config:
        case_sensitive = True
        env_file = ".env"
        extra = "ignore"

settings = Settings()
