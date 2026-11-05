# Model ORM tabel quiz_question: bank soal yang diisi admin. Satu tabel untuk dua jenis:
#   multiple_choice  -> arabic + meaning (jawaban benar) + transliteration
#   matching_image   -> arabic + gambar (image_path relatif terhadap UPLOAD_DIR)

from sqlalchemy import Column, DateTime, Integer, String

from app.core.database import Base
from app.utils.clock import utc_now

QUESTION_TYPES = ("multiple_choice", "matching_image")


class QuizQuestion(Base):
    __tablename__ = 'quiz_question'

    id = Column(Integer, primary_key=True, autoincrement=True)
    type = Column(String(20), nullable=False, index=True)
    arabic = Column(String(150), nullable=False)
    meaning = Column(String(255), nullable=True)
    transliteration = Column(String(150), nullable=True)
    image_path = Column(String(255), nullable=True)
    created_at = Column(DateTime, default=utc_now, nullable=False)
    updated_at = Column(DateTime, default=utc_now, onupdate=utc_now, nullable=False)
