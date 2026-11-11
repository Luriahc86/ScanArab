"""Masukkan soal matching kartun; tanpa --apply hanya melakukan pratinjau."""
import argparse
import io
import sys
import unicodedata
from pathlib import Path

from PIL import Image
from sqlalchemy import text

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from app.core.database import SessionLocal
from app.models.quiz_question import QuizQuestion
from app.schemas.question import MAX_QUESTIONS, QuestionCreate
from app.services.question_image_service import delete_image, save_image

ASSETS = Path(__file__).resolve().parents[1] / "assets" / "matching_cartoon"
ITEMS = [
    (355399, "كِتَابٌ", "Buku", "Kitabun"),
    (201984, "بَيْتٌ", "Rumah", "Baytun"),
    (25185, "تُفَّاحَةٌ", "Apel", "Tuffahah"),
    (172482, "سَيَّارَةٌ", "Mobil", "Sayyarah"),
    (312931, "قِطٌّ", "Kucing", "Qittun"),
    (241793, "سَمَكٌ", "Ikan", "Samakun"),
    (80, "شَجَرَةٌ", "Pohon", "Shajarah"),
    (206318, "شَمْسٌ", "Matahari", "Shamsun"),
    (211308, "مَوْزٌ", "Pisang", "Mawzun"),
    (74, "زَهْرَةٌ", "Bunga", "Zahrah"),
]


def key(value):
    return " ".join("".join(c for c in unicodedata.normalize("NFKD", value)
                            if not unicodedata.combining(c)).split()).casefold()


def source_image(path):
    with Image.open(path) as source:
        source.load()
        output = io.BytesIO()
        source.convert("RGBA").save(output, format="PNG")
        return output.getvalue()


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--apply", action="store_true")
    args = parser.parse_args()
    # Validate and prepare every file before making any database change.
    prepared = [(QuestionCreate(type="matching_image", arabic=arabic, meaning=meaning,
                               transliteration=transliteration), source_image(ASSETS / f"{image_id}.png"))
                for image_id, arabic, meaning, transliteration in ITEMS]
    with SessionLocal() as db:
        if args.apply and db.bind.dialect.name == "postgresql":
            db.execute(text("LOCK TABLE quiz_question IN EXCLUSIVE MODE"))
        existing = db.query(QuizQuestion).all()
        keys = {key(q.arabic) for q in existing if q.type == "matching_image"}
        new = [(item, image) for item, image in prepared if key(item.arabic) not in keys]
        if len(existing) + len(new) > MAX_QUESTIONS:
            raise ValueError("Bank soal penuh; tidak ada perubahan.")
        created_paths = []
        try:
            if args.apply:
                for item, image in new:
                    question = QuizQuestion(**item.model_dump())
                    db.add(question)
                    db.flush()
                    path = save_image(question.id, image)
                    created_paths.append(path)
                    question.image_path = path
                db.commit()
        except Exception:
            db.rollback()
            for path in created_paths:
                delete_image(path)
            raise
        print(f"Soal baru: {len(new)}; sudah ada: {len(prepared) - len(new)}; "
              f"total bank: {len(existing) + len(new)}")
        print("Tersimpan." if args.apply else "Pratinjau saja; tidak ada perubahan.")


if __name__ == "__main__":
    main()
