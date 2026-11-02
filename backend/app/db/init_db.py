# Pembuat tabel database dari definisi model ORM. Dipanggil otomatis saat aplikasi
# dinyalakan, dan bisa juga dijalankan sendiri dengan "python -m app.db.init_db".

from loguru import logger
from sqlalchemy import inspect, text

from app.core.database import engine, Base
from app.db.base import *

# create_all hanya membuat tabel yang belum ada; kolom baru di tabel lama harus
# ditambahkan sendiri di sini. Perintahnya aman diulang karena memakai IF NOT EXISTS.
# [NEXT] Kalau daftar ini makin panjang, pindah ke Alembic.
_ADDED_COLUMNS = [
    "ALTER TABLE users ADD COLUMN IF NOT EXISTS role VARCHAR(20) NOT NULL DEFAULT 'user'",
]

def init_db():
    Base.metadata.create_all(bind=engine)
    with engine.begin() as conn:
        for statement in _ADDED_COLUMNS:
            if engine.dialect.name == "sqlite":
                columns = {column["name"] for column in inspect(conn).get_columns("users")}
                if "role" not in columns:
                    conn.execute(text(
                        "ALTER TABLE users ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'user'"
                    ))
            else:
                conn.execute(text(statement))
    logger.info(f"Tabel database siap ({len(Base.metadata.tables)} tabel)")

if __name__ == "__main__":
    init_db()
