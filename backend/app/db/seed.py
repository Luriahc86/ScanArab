# Pengisi data awal tabel vocab_cache dari berkas seed_vocabulary.json. Dijalankan dengan
# "python -m app.db.seed" dan aman diulang: kata yang sudah ada hanya diperbarui artinya,
# hit_count dan waktu cache pertamanya tetap dipertahankan.

import json
from pathlib import Path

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


if __name__ == "__main__":
    init_db()
    created, updated = seed_vocabulary()
    print(f"Seed selesai: {created} kata baru, {updated} kata diperbarui.")
