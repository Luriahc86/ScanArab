# Endpoint pemeriksaan kesehatan layanan. Statusnya dilaporkan apa adanya, termasuk
# ketika OCR masih berjalan dalam mode tiruan, agar keadaan itu tidak tersembunyi.
#
# [FE] Boleh dipanggil saat splash screen. status "degraded" bukan berarti app tidak bisa
#      dipakai: cek services.ocr_engine; kalau "unavailable", nonaktifkan tombol scan
#      sementara, fitur lain (riwayat, kuis, statistik) tetap jalan selama database "ready".

import time

from fastapi import APIRouter
from pydantic import BaseModel
from sqlalchemy import text

from app.core.database import engine
from app.services.ocr_service import ocr_service

router = APIRouter()
start_time = time.time()


class HealthServices(BaseModel):
    api: str
    database: str
    ocr_engine: str
    translation_service: str


class HealthOut(BaseModel):
    status: str
    uptime_seconds: int
    services: HealthServices


def _database_status() -> str:
    try:
        with engine.connect() as connection:
            connection.execute(text("SELECT 1"))
        return "ready"
    except Exception:
        return "unavailable"


@router.get(
    "/health",
    response_model=HealthOut,
    summary="Cek status server, database, dan service ML",
    description="ocr_engine: ready | mock | unavailable. database: ready | unavailable.",
)
async def health_check():
    uptime = int(time.time() - start_time)
    ocr_status = await ocr_service.check_health()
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
