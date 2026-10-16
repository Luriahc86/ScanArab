"""Independent FastAPI entry point for the QARI-OCR persistent model service."""

from __future__ import annotations

import asyncio
import io
import tempfile
from pathlib import Path

from fastapi import FastAPI, File, HTTPException, UploadFile
from PIL import Image, UnidentifiedImageError

from config import get_settings
from qari_service import (
    InvalidImage,
    InvalidInferenceResponse,
    ModelServerTimeout,
    ModelServerUnavailable,
    QariService,
)
from schemas import OCRResponse, PredictCompatibilityResponse, ReadyResponse


ALLOWED_MEDIA_TYPES = {"image/jpeg", "image/png", "image/webp"}
app = FastAPI(title="QARI OCR API", description="Persistent QARI-OCR inference service.", version="1.0.0")


def _http_error(status_code: int, detail: str) -> HTTPException:
    return HTTPException(status_code=status_code, detail=detail)


def _validate_image(content: bytes) -> None:
    if not content:
        raise _http_error(400, "Image upload is empty.")
    try:
        with Image.open(io.BytesIO(content)) as image:
            image.verify()
    except (OSError, UnidentifiedImageError):
        raise _http_error(400, "The uploaded file is not a valid image.")


async def _recognize_uploaded_image(image: UploadFile) -> OCRResponse:
    settings = get_settings()
    if image.content_type not in ALLOWED_MEDIA_TYPES:
        raise _http_error(415, "File must be JPEG, PNG, or WEBP.")
    content = await image.read()
    if len(content) > settings.max_upload_mb * 1024 * 1024:
        raise _http_error(413, f"Image exceeds the {settings.max_upload_mb} MB upload limit.")
    _validate_image(content)

    suffix = Path(image.filename or "upload.jpg").suffix or ".jpg"
    temp_path: Path | None = None
    try:
        with tempfile.NamedTemporaryFile(delete=False, suffix=suffix) as temporary:
            temporary.write(content)
            temp_path = Path(temporary.name)
        try:
            return await asyncio.to_thread(QariService(settings).run_qari, temp_path)
        except ModelServerTimeout as exc:
            raise _http_error(504, "OCR inference timed out.") from exc
        except ModelServerUnavailable as exc:
            raise _http_error(503, "OCR model server is unavailable.") from exc
        except (InvalidInferenceResponse, InvalidImage) as exc:
            raise _http_error(502, "OCR model response could not be processed.") from exc
    finally:
        if temp_path is not None:
            temp_path.unlink(missing_ok=True)


@app.get("/")
async def root() -> dict[str, str]:
    return {"message": "QARI OCR API is running"}


@app.get("/health")
async def health() -> dict[str, str]:
    """Liveness only; use /ready to test the separate persistent model server."""
    return {"status": "ok"}


@app.get("/ready", response_model=ReadyResponse)
async def ready() -> ReadyResponse:
    if not await asyncio.to_thread(QariService().check_ready):
        raise _http_error(503, "OCR model server is not ready. Start llama-server and check /v1/models.")
    return ReadyResponse(status="ready", model_server="ready")


@app.post("/recognize", response_model=OCRResponse, summary="Recognize Arabic text")
async def recognize(image: UploadFile = File(...)) -> OCRResponse:
    return await _recognize_uploaded_image(image)


@app.post("/predict", response_model=PredictCompatibilityResponse, include_in_schema=False)
async def predict_for_existing_backend(image: UploadFile = File(...)) -> PredictCompatibilityResponse:
    """Compatibility adapter for the existing backend; no backend code is changed."""
    result = await _recognize_uploaded_image(image)
    return PredictCompatibilityResponse(
        harakat=result.harakat,
        confidence=result.confidence,
        word_raw=result.word,
    )
