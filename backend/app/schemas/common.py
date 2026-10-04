# Skema bersama untuk seluruh endpoint: bungkus respons sukses (ApiResponse), data
# berhalaman (Page), bentuk respons gagal (ErrorResponse), serta pembuat dokumentasi
# contoh error per endpoint agar Swagger menampilkan semua kemungkinan error-nya.

from typing import Any, Generic, Optional, TypeVar

from pydantic import BaseModel, Field

from app.core.errors import ERROR_CATALOG

T = TypeVar("T")


class ApiResponse(BaseModel, Generic[T]):
    status: str = Field(default="success", examples=["success"])
    code: int = Field(default=200, examples=[200])
    message: str
    data: Optional[T] = None
    meta: dict[str, Any] = Field(default_factory=dict, examples=[{"timestamp": "2026-10-04T08:00:00Z"}])


class Pagination(BaseModel):
    current_page: int
    total_pages: int
    total_items: int
    limit: int


class Page(BaseModel, Generic[T]):
    items: list[T]
    pagination: Pagination


def build_pagination(page: int, limit: int, total: int) -> Pagination:
    total_pages = max(1, (total + limit - 1) // limit)
    return Pagination(current_page=page, total_pages=total_pages, total_items=total, limit=limit)


class FieldError(BaseModel):
    field: str = Field(examples=["email"])
    message: str = Field(examples=["Format tidak valid."])


class ErrorMeta(BaseModel):
    timestamp: str
    request_id: Optional[str] = None


class ErrorResponse(BaseModel):
    status: str = Field(default="error", examples=["error"])
    code: int
    error_code: str
    message: str
    errors: Optional[list[FieldError]] = None
    meta: ErrorMeta


_ALWAYS_POSSIBLE = ("VALIDATION_ERROR", "INTERNAL_ERROR", "DATABASE_UNAVAILABLE")


def error_responses(*codes: str, include_defaults: bool = True) -> dict[int | str, dict]:
    """Dokumentasi OpenAPI untuk kode-kode error yang bisa dikembalikan sebuah endpoint."""
    all_codes = list(codes) + (list(_ALWAYS_POSSIBLE) if include_defaults else [])
    responses: dict[int | str, dict] = {}

    for error_code in dict.fromkeys(all_codes):
        status_code, message = ERROR_CATALOG[error_code]
        example_errors = (
            [{"field": "email", "message": "Format tidak valid."}]
            if error_code == "VALIDATION_ERROR" else None
        )
        entry = responses.setdefault(status_code, {
            "model": ErrorResponse,
            "description": "",
            "content": {"application/json": {"examples": {}}},
        })
        entry["description"] = ", ".join(filter(None, [entry["description"], error_code]))
        entry["content"]["application/json"]["examples"][error_code] = {
            "summary": message,
            "value": {
                "status": "error",
                "code": status_code,
                "error_code": error_code,
                "message": message,
                "errors": example_errors,
                "meta": {"timestamp": "2026-10-04T08:00:00Z", "request_id": "ab12cd34"},
            },
        }

    return responses
