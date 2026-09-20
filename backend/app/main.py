# Titik masuk aplikasi FastAPI: memasang CORS, menyiapkan tabel database dan
# memuat model OCR saat startup, lalu mendaftarkan seluruh router versi 1.

from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from slowapi import _rate_limit_exceeded_handler
from slowapi.errors import RateLimitExceeded

from app.api.v1.api import api_router
from app.core.config import settings
from app.core.limiter import limiter
from app.db.init_db import init_db
from app.services.ocr_service import ocr_service


@asynccontextmanager
async def lifespan(app: FastAPI):
    if settings.SECRET_KEY_IS_EPHEMERAL:
        print("[Warning] SECRET_KEY belum diisi di .env. Kunci acak sementara dipakai, sehingga semua token login hangus setiap server dimatikan.")

    try:
        init_db()
    except Exception as e:
        print(f"[Warning] Database belum siap ({e}). Endpoint yang memakai database akan gagal.")

    ocr_service.load_model()
    yield


app = FastAPI(
    title=settings.PROJECT_NAME,
    openapi_url=f"{settings.API_V1_STR}/openapi.json",
    docs_url="/docs",
    redoc_url="/redoc",
    lifespan=lifespan
)

app.state.limiter = limiter
app.add_exception_handler(RateLimitExceeded, _rate_limit_exceeded_handler)

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.BACKEND_CORS_ORIGINS,
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(api_router, prefix=settings.API_V1_STR)


@app.get("/")
def root():
    return {
        "message": "Welcome to MufradatAR Backend API",
        "docs": "/docs",
        "version": "1.0.0"
    }


if __name__ == "__main__":
    import uvicorn
    uvicorn.run("app.main:app", host="0.0.0.0", port=8000, reload=True)
