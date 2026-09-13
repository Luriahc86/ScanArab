from datetime import datetime
from sqlalchemy import Column, Integer, String, Boolean, DateTime, ForeignKey
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import relationship
from app.core.database import Base

class QuizAttempt(Base):
    __tablename__ = 'quiz_attempt'

    id = Column(Integer, primary_key=True, autoincrement=True)
    session_id = Column(UUID(as_uuid=True), ForeignKey('sessions.session_id', ondelete='CASCADE'), nullable=False, index=True)
    scan_id = Column(Integer, ForeignKey('scan_history.id', ondelete='SET NULL'), nullable=True, index=True)
    question_type = Column(String(50), nullable=False)
    selected_answer = Column(String(255), nullable=False)
    correct_answer = Column(String(255), nullable=False)
    is_correct = Column(Boolean, nullable=False)
    answered_at = Column(DateTime, default=datetime.utcnow, nullable=False)

    session = relationship('Session', back_populates='quiz_attempts')
    scan_history = relationship('ScanHistory', back_populates='quiz_attempts')
