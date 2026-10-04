# Pengisi data awal tabel vocab_cache dari berkas seed_vocabulary.json. Berjalan otomatis
# saat startup bila kamus masih kosong, atau manual dengan "python -m app.db.seed". Aman
# diulang: kata yang sudah ada hanya diperbarui artinya, hit_count dan waktu cache
# pertamanya tetap dipertahankan.

import json
from pathlib import Path

from loguru import logger

from app.core.database import SessionLocal
from app.db.init_db import init_db
from app.models.vocab_cache import VocabCache

SEED_FILE = Path(__file__).with_name("seed_vocabulary.json")


def load_seed_entries() -> list[dict]:
    with SEED_FILE.open(encoding="utf-8") as f:
        return json.load(f)


def seed_vocabulary() -> tuple[int, int]:
    entries = load_seed_entries()
    created = updated = 0

    db = SessionLocal()
    try:
        for entry in entries:
            vocab = db.query(VocabCache).filter(VocabCache.word == entry["word"]).one_or_none()

            if vocab is None:
                db.add(VocabCache(**entry))
                created += 1
            else:
                vocab.harakat_text = entry["harakat_text"]
                vocab.meaning = entry["meaning"]
                vocab.phonetic = entry.get("phonetic")
                vocab.part_of_speech = entry.get("part_of_speech")
                updated += 1

        db.commit()
    finally:
        db.close()

    return created, updated


def seed_if_empty() -> None:
    """Dipanggil saat startup agar kuis langsung bisa dipakai di database yang baru dibuat."""
    db = SessionLocal()
    try:
        is_empty = db.query(VocabCache.word_id).first() is None
    finally:
        db.close()

    if is_empty:
        created, _ = seed_vocabulary()
        logger.info(f"Kamus masih kosong, {created} kata awal dimasukkan dari {SEED_FILE.name}")


if __name__ == "__main__":
    from app.core.logging import setup_logging

    setup_logging()
    init_db()
    created, updated = seed_vocabulary()
    logger.info(f"Seed selesai: {created} kata baru, {updated} kata diperbarui.")
