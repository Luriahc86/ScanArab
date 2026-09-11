import time
from fastapi import APIRouter

router = APIRouter()
start_time = time.time()

@router.get("/health")
async def health_check():
    uptime = int(time.time() - start_time)
    return {
        "status": "healthy",
        "uptime_seconds": uptime,
        "services": {
            "api": "ready",
            "ocr_engine": "ready",
            "translation_service": "ready"
        }
    }

