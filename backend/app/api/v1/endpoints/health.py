# Endpoint pemeriksaan kesehatan layanan. Statusnya dilaporkan apa adanya, termasuk
# ketika mesin OCR masih berjalan dalam mode tiruan, agar keadaan itu tidak tersembunyi.

import time
from fastapi import APIRouter

from app.core.database import engine
from app.services.ocr_service import ocr_service
from sqlalchemy import text

router = APIRouter()
start_time = time.time()


def _database_status() -> str:
    try:
        with engine.connect() as connection:
            connection.execute(text("SELECT 1"))
        return "ready"
    except Exception:
        return "unavailable"


@router.get("/health")
async def health_check():
    uptime = int(time.time() - start_time)
    ocr_status = "mock" if ocr_service.is_mock else "ready"
    database_status = _database_status()
    healthy = database_status == "ready" and ocr_status == "ready"

    return {
        "status": "healthy" if healthy else "degraded",
        "uptime_seconds": uptime,
        "services": {
            "api": "ready",
            "database": database_status,
            "ocr_engine": ocr_status,
            "translation_service": "ready"
        }
    }
