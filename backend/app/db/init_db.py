# Pembuat tabel database dari definisi model ORM. Dipanggil otomatis saat aplikasi
# dinyalakan, dan bisa juga dijalankan sendiri dengan "python -m app.db.init_db".

from loguru import logger

from app.core.database import engine, Base
from app.db.base import *
from app.models.question import Question
from sqlalchemy import inspect, text

def init_db():
    new_bank = not inspect(engine).has_table("questions")
    Base.metadata.create_all(bind=engine)
    if "is_admin" not in {c["name"] for c in inspect(engine).get_columns("users")}:
        with engine.begin() as connection:
            connection.execute(text("ALTER TABLE users ADD COLUMN is_admin BOOLEAN NOT NULL DEFAULT FALSE"))
    if "quiz_type" not in {c["name"] for c in inspect(engine).get_columns("questions")}:
        with engine.begin() as connection:
            connection.execute(text("ALTER TABLE questions ADD COLUMN quiz_type VARCHAR(30) NOT NULL DEFAULT 'multiple_choice'"))
    logger.info(f"Tabel database siap ({len(Base.metadata.tables)} tabel)")
    if new_bank:
        from app.db.seed_questions import seed_questions
        from app.core.database import SessionLocal
        with SessionLocal() as db:
            seed_questions(db)

if __name__ == "__main__":
    init_db()
