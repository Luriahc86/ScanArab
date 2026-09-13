from datetime import datetime
from sqlalchemy import Column, Integer, Float, DateTime, ForeignKey
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import relationship
from app.core.database import Base

class ScanHistory(Base):
    __tablename__ = 'scan_history'

    id = Column(Integer, primary_key=True, autoincrement=True)
    session_id = Column(UUID(as_uuid=True), ForeignKey('sessions.session_id', ondelete='CASCADE'), nullable=False, index=True)
    word_id = Column(Integer, ForeignKey('vocab_cache.word_id', ondelete='SET NULL'), nullable=True, index=True)
    confidence = Column(Float, default=0.0, nullable=False)
    latency_ms = Column(Integer, default=0, nullable=False)
    scanned_at = Column(DateTime, default=datetime.utcnow, nullable=False)

    session = relationship('Session', back_populates='scan_histories')
    vocab = relationship('VocabCache', back_populates='scan_histories')
    quiz_attempts = relationship('QuizAttempt', back_populates='scan_history')
