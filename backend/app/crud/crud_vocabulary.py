# Operasi database untuk tabel vocab_cache: kamus hasil OCR yang dipakai bersama
# semua pengguna, sehingga kata yang pernah dikenali tidak perlu diterjemahkan ulang.

from datetime import datetime
from typing import Optional

from sqlalchemy.orm import Session as DBSession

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
