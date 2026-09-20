# Operasi database untuk tabel scan_history: mencatat setiap hasil scan
# yang berhasil dikenali beserta sesi, kata, tingkat keyakinan, dan latensinya.

from typing import Optional

from sqlalchemy.orm import Session as DBSession

from app.models.scan_history import ScanHistory


def create_scan(
    db: DBSession,
    session_id,
    word_id: Optional[int],
    confidence: float,
    latency_ms: int
) -> ScanHistory:
    scan = ScanHistory(
        session_id=session_id,
        word_id=word_id,
        confidence=confidence,
        latency_ms=latency_ms
    )
    db.add(scan)
    db.flush()
    return scan
