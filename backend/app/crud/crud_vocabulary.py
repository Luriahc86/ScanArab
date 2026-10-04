# Operasi database untuk tabel vocab_cache: kamus hasil OCR yang dipakai bersama
# semua pengguna, sehingga kata yang pernah dikenali tidak perlu diterjemahkan ulang.

from datetime import datetime
from typing import Optional

from sqlalchemy import or_
from sqlalchemy.orm import Session as DBSession

from app.models.scan_history import ScanHistory
from app.models.vocab_cache import VocabCache


def get_by_word(db: DBSession, word: str) -> Optional[VocabCache]:
    return db.query(VocabCache).filter(VocabCache.word == word).one_or_none()


def register_hit(db: DBSession, vocab: VocabCache) -> VocabCache:
    vocab.hit_count += 1
    vocab.last_used_at = datetime.utcnow()
    db.flush()
    return vocab


def create_word(
    db: DBSession,
    word: str,
    harakat_text: str,
    meaning: str,
    phonetic: Optional[str] = None,
    part_of_speech: Optional[str] = None
) -> VocabCache:
    vocab = VocabCache(
        word=word,
        harakat_text=harakat_text,
        meaning=meaning,
        phonetic=phonetic,
        part_of_speech=part_of_speech
    )
    db.add(vocab)
    db.flush()
    return vocab


def get_by_id(db: DBSession, word_id: int) -> Optional[VocabCache]:
    return db.query(VocabCache).filter(VocabCache.word_id == word_id).one_or_none()


def get_by_ids(db: DBSession, word_ids: list[int]) -> dict[int, VocabCache]:
    rows = db.query(VocabCache).filter(VocabCache.word_id.in_(word_ids)).all()
    return {vocab.word_id: vocab for vocab in rows}


def list_words(
    db: DBSession,
    search: Optional[str],
    page: int,
    limit: int
) -> tuple[list[VocabCache], int]:
    query = db.query(VocabCache)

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
        query.order_by(VocabCache.word_id)
        .offset((page - 1) * limit)
        .limit(limit)
        .all()
    )
    return items, total


def all_words(db: DBSession) -> list[VocabCache]:
    # [NEXT] Kuis memuat seluruh kamus ke memori. Masih ringan untuk ribuan kata; kalau
    #        kamus sudah puluhan ribu kata, ganti dengan ORDER BY random() LIMIT di SQL.
    return db.query(VocabCache).all()


def scanned_word_ids(db: DBSession, owner_filter) -> set[int]:
    rows = (
        db.query(ScanHistory.word_id)
        .filter(owner_filter, ScanHistory.word_id.is_not(None))
        .distinct()
        .all()
    )
    return {row[0] for row in rows}
