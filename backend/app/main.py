# Titik masuk aplikasi FastAPI: menyiapkan logging, memasang CORS, pembatas laju, dan
# penanganan error terpusat, menyiapkan tabel database (plus kamus awal bila masih kosong)
# saat startup, lalu mendaftarkan seluruh router versi 1. Setiap permintaan yang masuk
# diberi nomor penelusuran sendiri.

import time
import uuid
from contextlib import asynccontextmanager

from fastapi import FastAPI, Request
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles
from loguru import logger

from app.api.v1.api import api_router
from app.core.api_docs import build_description
from app.core.config import settings
from app.core.errors import register_error_handlers
from app.core.limiter import limiter
from app.core.logging import setup_logging
from app.db.init_db import init_db
from app.db.seed import seed_if_empty
from app.services.ocr_service import MOCK_WARNING, ocr_service
from app.services.question_image_service import UPLOAD_ROOT

setup_logging()


@asynccontextmanager
async def lifespan(app: FastAPI):
    logger.info(f"{settings.PROJECT_NAME} sedang dinyalakan")

    if settings.PUBLIC_SERVER_MODE:
        if settings.SECRET_KEY_IS_EPHEMERAL or settings.RESET_TOKEN_IN_RESPONSE or not settings.RATE_LIMIT_ENABLED:
            raise RuntimeError("Konfigurasi keamanan backend publik belum siap.")
        if not settings.PUBLIC_BASE_URL.startswith("https://"):
            raise RuntimeError("PUBLIC_BASE_URL harus memakai HTTPS pada server publik.")

    if settings.SECRET_KEY_IS_EPHEMERAL:
        logger.warning(
            "SECRET_KEY belum diisi di .env. Kunci acak sementara dipakai, "
            "sehingga semua token login hangus setiap server dimatikan."
        )

    if not settings.RATE_LIMIT_ENABLED:
        logger.warning("Pembatas laju permintaan sedang dimatikan (RATE_LIMIT_ENABLED=false)")

    try:
        init_db()
        seed_if_empty()
    except Exception as e:
        logger.error(f"Database belum siap: {e}. Endpoint yang memakai database akan gagal.")
        if settings.PUBLIC_SERVER_MODE:
            raise

    if ocr_service.is_mock:
        logger.warning(MOCK_WARNING)
    else:
        logger.info(f"OCR memakai service ML di {settings.QARI_OCR_URL or settings.ML_SERVICE_URL}")

    logger.info("Aplikasi siap menerima permintaan")
    yield
    logger.info("Aplikasi dimatikan")


app = FastAPI(
    title=settings.PROJECT_NAME,
    version="1.0.0",
    description=build_description(),
    openapi_url=f"{settings.API_V1_STR}/openapi.json",
    docs_url="/docs",
    redoc_url="/redoc",
    lifespan=lifespan
)

app.state.limiter = limiter
register_error_handlers(app)

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.BACKEND_CORS_ORIGINS,
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)


@app.middleware("http")
async def log_requests(request: Request, call_next):
    request_id = uuid.uuid4().hex[:8]
    request.state.request_id = request_id
    started_at = time.perf_counter()

    with logger.contextualize(request_id=request_id):
        try:
            response = await call_next(request)
        except Exception:
            elapsed_ms = int((time.perf_counter() - started_at) * 1000)
            logger.exception(
                f"{request.method} {request.url.path} gagal tanpa tertangani "
                f"setelah {elapsed_ms}ms"
            )
            raise

        elapsed_ms = int((time.perf_counter() - started_at) * 1000)
        level = "WARNING" if response.status_code >= 400 else "INFO"
        logger.log(
            level,
            f"{request.method} {request.url.path} -> {response.status_code} ({elapsed_ms}ms)"
        )

        response.headers["X-Request-ID"] = request_id
        return response


app.include_router(api_router, prefix=settings.API_V1_STR)

# Gambar soal Matching (lihat app/services/question_image_service.py).
UPLOAD_ROOT.mkdir(parents=True, exist_ok=True)
app.mount("/uploads", StaticFiles(directory=UPLOAD_ROOT), name="uploads")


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
