import os
from pydantic_settings import BaseSettings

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

    # CORS
    BACKEND_CORS_ORIGINS: list[str] = ["*"]

    class Config:
        case_sensitive = True

settings = Settings()

