# Model ORM tabel vocab_cache: kamus bersama hasil OCR beserta harakat, arti,
# transliterasi, jenis kata, dan penghitung seberapa sering kata itu dikenali.

from sqlalchemy import Column, Integer, String, DateTime
from sqlalchemy.orm import relationship
from app.core.database import Base
from app.utils.clock import utc_now

class VocabCache(Base):
    __tablename__ = 'vocab_cache'

    word_id = Column(Integer, primary_key=True, autoincrement=True)
    word = Column(String(100), unique=True, nullable=False, index=True)
    harakat_text = Column(String(150), nullable=False)
    meaning = Column(String(255), nullable=False)
    phonetic = Column(String(150), nullable=True)
    part_of_speech = Column(String(50), nullable=True)
    first_cached_at = Column(DateTime, default=utc_now, nullable=False)
    last_used_at = Column(DateTime, default=utc_now, onupdate=utc_now, nullable=False)
    hit_count = Column(Integer, default=1, nullable=False)

    scan_histories = relationship('ScanHistory', back_populates='vocab')
