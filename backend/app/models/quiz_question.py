from sqlalchemy import Boolean, Column, DateTime, Integer, JSON, String

from app.core.database import Base
from app.utils.clock import utc_now


class QuizQuestion(Base):
    __tablename__ = "quiz_question"

    id = Column(Integer, primary_key=True, autoincrement=True)
    question_type = Column(String(30), nullable=False, index=True)
    arabic_text = Column(String(255), nullable=False)
    indonesian_text = Column(String(255), nullable=True)
    transliteration = Column(String(255), nullable=True)
    options = Column(JSON, nullable=True)
    correct_answer = Column(String(255), nullable=True)
    image_url = Column(String(500), nullable=True)
    is_active = Column(Boolean, nullable=False, default=True, index=True)
    created_at = Column(DateTime, nullable=False, default=utc_now)
    updated_at = Column(DateTime, nullable=False, default=utc_now, onupdate=utc_now)
