# Operasi database untuk tabel scan_history: mencatat setiap hasil scan yang berhasil
# dikenali, membaca, mencari, dan menghapus riwayat milik satu user/sesi, serta
# menghitung angka untuk statistik belajar.

from datetime import datetime
from typing import Optional

from sqlalchemy import distinct, func, or_
from sqlalchemy.orm import Session as DBSession, joinedload

from app.models.scan_history import ScanHistory
from app.models.vocab_cache import VocabCache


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


def list_scans(
    db: DBSession,
    owner_filter,
    search: Optional[str],
    page: int,
    limit: int
) -> tuple[list[ScanHistory], int]:
    query = (
        db.query(ScanHistory)
        .outerjoin(VocabCache, ScanHistory.word_id == VocabCache.word_id)
        .filter(owner_filter)
    )

    if search:
        pattern = f"%{search}%"
        query = query.filter(or_(
            VocabCache.word.ilike(pattern),
            VocabCache.harakat_text.ilike(pattern),
            VocabCache.meaning.ilike(pattern),
            VocabCache.phonetic.ilike(pattern),
        ))

    total = query.count()
    items = (
        query.options(joinedload(ScanHistory.vocab))
        .order_by(ScanHistory.scanned_at.desc(), ScanHistory.id.desc())
        .offset((page - 1) * limit)
        .limit(limit)
        .all()
    )
    return items, total


def get_scan(db: DBSession, scan_id: int, owner_filter) -> Optional[ScanHistory]:
    return (
        db.query(ScanHistory)
        .options(joinedload(ScanHistory.vocab))
        .filter(ScanHistory.id == scan_id, owner_filter)
        .one_or_none()
    )


def delete_scan(db: DBSession, scan: ScanHistory) -> None:
    db.delete(scan)
    db.flush()


def count_scans(db: DBSession, owner_filter) -> tuple[int, int]:
    """Mengembalikan (jumlah scan, jumlah kata unik yang pernah di-scan)."""
    total, unique = db.query(
        func.count(ScanHistory.id),
        func.count(distinct(ScanHistory.word_id)),
    ).filter(owner_filter).one()
    return total or 0, unique or 0


def scans_between(db: DBSession, owner_filter, start: datetime, end: datetime) -> list[tuple]:
    """Daftar (scanned_at, word_id) dalam rentang waktu UTC [start, end)."""
    return (
        db.query(ScanHistory.scanned_at, ScanHistory.word_id)
        .filter(owner_filter, ScanHistory.scanned_at >= start, ScanHistory.scanned_at < end)
        .all()
    )
