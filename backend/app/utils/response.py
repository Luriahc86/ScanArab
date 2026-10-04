# Pembentuk bungkus respons JSON yang seragam untuk seluruh endpoint. Respons sukses
# memakai format status/code/message/data/meta yang sudah dipakai sejak awal, dan respons
# gagal memakai bentuk yang sama ditambah error_code dan errors (lihat app/core/errors.py).

from datetime import datetime
from typing import Any, Optional


def _timestamp() -> str:
    return datetime.utcnow().isoformat() + "Z"


def success_response(
    message: str,
    data: Any = None,
    code: int = 200,
    meta: Optional[dict] = None
) -> dict:
    merged_meta = {"timestamp": _timestamp()}
    if meta:
        merged_meta.update(meta)

    return {
        "status": "success",
        "code": code,
        "message": message,
        "data": data,
        "meta": merged_meta
    }


def error_response(
    code: int,
    error_code: str,
    message: str,
    errors: Optional[list] = None,
    request_id: Optional[str] = None
) -> dict:
    return {
        "status": "error",
        "code": code,
        "error_code": error_code,
        "message": message,
        "errors": errors,
        "meta": {"timestamp": _timestamp(), "request_id": request_id}
    }
