# Pembentuk bungkus respons JSON yang seragam untuk seluruh endpoint,
# mengikuti format status/code/message/data/meta yang sudah dipakai sejak awal.

from datetime import datetime
from typing import Any, Optional


def success_response(
    message: str,
    data: Any = None,
    code: int = 200,
    meta: Optional[dict] = None
) -> dict:
    merged_meta = {"timestamp": datetime.utcnow().isoformat() + "Z"}
    if meta:
        merged_meta.update(meta)

    return {
        "status": "success",
        "code": code,
        "message": message,
        "data": data,
        "meta": merged_meta
    }
