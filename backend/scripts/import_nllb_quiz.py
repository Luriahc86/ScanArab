"""Gabungkan dataset evaluasi NLLB ke bank soal. Tanpa --apply hanya pratinjau.

Jalankan dari folder backend: python scripts/import_nllb_quiz.py [--apply]
Dataset ini belum divalidasi ahli; periksa kata bermakna ganda sebelum dipakai.
"""
import argparse
import csv
import sys
import unicodedata
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from sqlalchemy import text
from app.core.database import SessionLocal
from app.models.quiz_question import QuizQuestion
from app.schemas.question import MAX_QUESTIONS, QuestionCreate

DATASET = Path(__file__).resolve().parents[2] / "ai/nllb_translation/evaluation/data/vocabulary_50.csv"


def arabic_key(value):
    return " ".join("".join(c for c in unicodedata.normalize("NFKD", value)
                            if not unicodedata.combining(c)).split()).casefold()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apply", action="store_true", help="Simpan hasil ke database")
    args = parser.parse_args()
    with DATASET.open(encoding="utf-8", newline="") as f:
        rows = list(csv.DictReader(f))
    if len(rows) != 50:
        raise ValueError("Dataset evaluasi harus berisi 50 baris.")

    with SessionLocal() as db:
        if args.apply and db.bind.dialect.name == "postgresql":
            db.execute(text("LOCK TABLE quiz_question IN EXCLUSIVE MODE"))
        existing = db.query(QuizQuestion).all()
        keys = {arabic_key(q.arabic) for q in existing if q.type == "multiple_choice"}
        meanings = {q.meaning.strip().casefold() for q in existing if q.type == "multiple_choice" and q.meaning}
        added = []
        skipped = []
        for row in rows:
            arabic = row["arabic_diacritized"].strip() or row["arabic"].strip()
            meaning = row["reference_indonesian"].split("|")[0].strip()
            key = arabic_key(arabic)
            if key in keys or meaning.casefold() in meanings:
                skipped.append(row["id"])
                continue
            item = QuestionCreate(type="multiple_choice", arabic=arabic, meaning=meaning)
            added.append(item)
            keys.add(key)
            meanings.add(meaning.casefold())
        if len(existing) + len(added) > MAX_QUESTIONS:
            raise ValueError("Jumlah gabungan akan melebihi batas bank soal; tidak ada data yang disimpan.")
        if args.apply:
            db.add_all(QuizQuestion(**item.model_dump()) for item in added)
            db.commit()
        print(f"Data sebelumnya: {len(existing)}; ditambahkan: {len(added)}; dilewati karena sama: {len(skipped)}; total: {len(existing) + len(added)}")
        print("Disimpan." if args.apply else "Pratinjau saja; tidak ada perubahan.")


if __name__ == "__main__":
    main()
