# Konfigurasi terpusat aplikasi. Seluruh nilai sensitif wajib datang dari environment
# variable atau file .env; tidak ada kredensial maupun kunci yang ditulis di dalam kode.

import os
import secrets
import sys

from pydantic_settings import BaseSettings, SettingsConfigDict

MISSING_DATABASE_URL = (
    "DATABASE_URL belum diisi. Salin backend/.env.example menjadi backend/.env, "
    "lalu isi alamat database beserta user dan passwordnya."
)

class Settings(BaseSettings):
    PROJECT_NAME: str = "MufradatAR Backend"
    API_V1_STR: str = "/api/v1"

    # QARI-OCR berjalan sebagai service terpisah. Bila kosong, pengaturan ML_SERVICE_URL
    # lama masih didukung agar deployment yang belum dimigrasikan tidak langsung putus.
    QARI_OCR_URL: str = os.getenv("QARI_OCR_URL", "").rstrip("/")
    QARI_OCR_TIMEOUT_SEC: float = float(os.getenv("QARI_OCR_TIMEOUT_SEC", "30"))

    # Kontrak ML lama. Dipertahankan sementara untuk kompatibilitas deployment sebelumnya.
    # Service QARI baru memakai QARI_OCR_URL dan endpoint /recognize.
    ML_SERVICE_URL: str = os.getenv("ML_SERVICE_URL", "").rstrip("/")
    ML_API_KEY: str = os.getenv("ML_API_KEY", "")
    ML_TIMEOUT_SECONDS: float = float(os.getenv("ML_TIMEOUT_SECONDS", "30"))
    MAX_UPLOAD_MB: int = int(os.getenv("MAX_UPLOAD_MB", "5"))

    # Image Preprocessing Sisi Server
    IMAGE_MAX_DIMENSION: int = int(os.getenv("IMAGE_MAX_DIMENSION", "1280"))
    IMAGE_JPEG_QUALITY: int = int(os.getenv("IMAGE_JPEG_QUALITY", "85"))
    IMAGE_ENHANCE_CONTRAST: bool = os.getenv("IMAGE_ENHANCE_CONTRAST", "false").lower() == "true"

    # Zona waktu untuk pengelompokan statistik harian/mingguan (WIB = 7).
    TIMEZONE_OFFSET_HOURS: int = int(os.getenv("TIMEZONE_OFFSET_HOURS", "7"))

    # NLLB-200 lokal berjalan sebagai service terpisah. Bila URL ini diisi, backend tidak
    # meneruskan request ke Hugging Face.
    NLLB_TRANSLATION_URL: str = os.getenv("NLLB_TRANSLATION_URL", "").rstrip("/")
    NLLB_TIMEOUT_SEC: float = float(os.getenv("NLLB_TIMEOUT_SEC", "15"))

    # Translation legacy / fallback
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
    RATE_LIMIT_TRANSLATE: str = os.getenv("RATE_LIMIT_TRANSLATE", "30/minute")

    # Logging
    LOG_LEVEL: str = os.getenv("LOG_LEVEL", "INFO").upper()
    LOG_FILE: str = os.getenv("LOG_FILE", "logs/app.log")
    LOG_ROTATION: str = os.getenv("LOG_ROTATION", "00:00")
    LOG_RETENTION: str = os.getenv("LOG_RETENTION", "14 days")

    # CORS
    BACKEND_CORS_ORIGINS: list[str] = ["*"]

    model_config = SettingsConfigDict(
        case_sensitive=True,
        env_file=".env",
        extra="ignore",
    )

settings = Settings()

if not settings.DATABASE_URL:
    if "pytest" in sys.modules or os.getenv("TESTING", "").lower() == "true":
        settings.DATABASE_URL = "sqlite:///:memory:"
    else:
        raise RuntimeError(MISSING_DATABASE_URL)

if not settings.SECRET_KEY:
    settings.SECRET_KEY = secrets.token_urlsafe(48)
    settings.SECRET_KEY_IS_EPHEMERAL = True
