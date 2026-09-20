# Pembuat tabel database dari definisi model ORM. Dipanggil otomatis saat aplikasi
# dinyalakan, dan bisa juga dijalankan sendiri dengan "python -m app.db.init_db".

from loguru import logger

from app.core.database import engine, Base
from app.db.base import *

def init_db():
    Base.metadata.create_all(bind=engine)
    logger.info(f"Tabel database siap ({len(Base.metadata.tables)} tabel)")

if __name__ == "__main__":
    init_db()
