from datetime import datetime
from fastapi import APIRouter, Query
from typing import Optional

router = APIRouter()

@router.get("/history")
async def get_history(
    session_id: Optional[str] = Query(None),
    page: int = Query(1, ge=1),
    limit: int = Query(20, ge=1, le=100)
):
    # Dummy mock data untuk prototyping
    items = [
        {
            "id": 1,
            "word_raw": "كتاب",
            "harakat": "كِتَابٌ",
            "translation": "Buku",
            "scanned_at": datetime.utcnow().isoformat() + "Z"
        },
        {
            "id": 2,
            "word_raw": "قلم",
            "harakat": "قَلَمٌ",
            "translation": "Pena",
            "scanned_at": datetime.utcnow().isoformat() + "Z"
        }
    ]
    return {
        "status": "success",
        "code": 200,
        "message": "History retrieved",
        "data": {
            "items": items,
            "pagination": {
                "current_page": page,
                "total_pages": 1,
                "total_items": len(items),
                "limit": limit
            }
        },
        "meta": {
            "timestamp": datetime.utcnow().isoformat() + "Z"
        }
    }

