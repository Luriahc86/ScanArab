"""FastAPI entry point for the independent NLLB translation service."""

from __future__ import annotations

import asyncio
import logging
from contextlib import asynccontextmanager

from fastapi import FastAPI, Request
from fastapi.encoders import jsonable_encoder
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse

from config import Settings, get_settings
from exceptions import TranslationServiceError
from schemas import ErrorResponse, ReadyResponse, TranslateRequest, TranslationResponse
from translation_service import TranslationService


logger = logging.getLogger(__name__)


@asynccontextmanager
async def translation_lifespan(app: FastAPI):
    """Start one backend instance per process; errors surface through /ready and /translate."""
    await asyncio.to_thread(app.state.translation_service.startup)
    try:
        yield
    finally:
        await asyncio.to_thread(app.state.translation_service.shutdown)


def create_app(service: TranslationService | None = None, settings: Settings | None = None) -> FastAPI:
    runtime_settings = settings or get_settings()
    app = FastAPI(
        title="NLLB Arabic-to-Indonesian Translation API",
        description="Independent Hugging Face-backed NLLB-200 translation service.",
        version="1.0.0",
        lifespan=translation_lifespan,
    )
    app.state.translation_service = service or TranslationService(runtime_settings)

    @app.exception_handler(TranslationServiceError)
    async def translation_error_handler(_request: Request, error: TranslationServiceError) -> JSONResponse:
        return JSONResponse(
            status_code=error.status_code,
            content=ErrorResponse(error_code=error.error_code, message=error.public_message).model_dump(),
        )

    @app.exception_handler(RequestValidationError)
    async def validation_error_handler(_request: Request, error: RequestValidationError) -> JSONResponse:
        return JSONResponse(
            status_code=422,
            content=ErrorResponse(
                error_code="VALIDATION_ERROR",
                message="Request validation failed.",
                errors=jsonable_encoder(error.errors()),
            ).model_dump(),
        )

    @app.exception_handler(Exception)
    async def unexpected_error_handler(_request: Request, error: Exception) -> JSONResponse:
        logger.error("Unhandled translation service error: %s", type(error).__name__)
        return JSONResponse(
            status_code=500,
            content=ErrorResponse(
                error_code="TRANSLATION_INTERNAL_ERROR",
                message="Translation service encountered an unexpected error.",
            ).model_dump(),
        )

    @app.get("/")
    async def root() -> dict[str, str]:
        return {"message": "NLLB translation API is running"}

    @app.get("/health")
    async def health() -> dict[str, str]:
        return {"status": "ok"}

    @app.get("/ready", response_model=ReadyResponse)
    async def ready(request: Request) -> ReadyResponse:
        readiness = await asyncio.to_thread(request.app.state.translation_service.readiness)
        return ReadyResponse(**readiness)

    @app.post(
        "/translate",
        response_model=TranslationResponse,
        responses={
            422: {"model": ErrorResponse},
            429: {"model": ErrorResponse},
            502: {"model": ErrorResponse},
            503: {"model": ErrorResponse},
            504: {"model": ErrorResponse},
        },
    )
    async def translate(payload: TranslateRequest, request: Request) -> TranslationResponse:
        result = await asyncio.to_thread(
            request.app.state.translation_service.translate,
            payload.text,
            payload.src_lang,
            payload.tgt_lang,
        )
        return TranslationResponse(**result.__dict__)

    return app


app = create_app()
