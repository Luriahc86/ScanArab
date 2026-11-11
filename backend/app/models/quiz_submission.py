from sqlalchemy import Column, ForeignKey, Integer, JSON, String, UniqueConstraint
from sqlalchemy.dialects.postgresql import UUID

from app.core.database import Base


class QuizSubmission(Base):
    """Hasil submit disimpan bersama jawaban untuk menangani pengiriman ulang."""
    __tablename__ = "quiz_submissions"
    __table_args__ = (UniqueConstraint("session_id", "kind", "request_key", name="uq_quiz_submission_request"),)

    id = Column(Integer, primary_key=True)
    session_id = Column(UUID(as_uuid=True), ForeignKey("sessions.session_id", ondelete="CASCADE"), nullable=False)
    kind = Column(String(20), nullable=False)
    request_key = Column(String(64), nullable=False)
    payload_hash = Column(String(64), nullable=False)
    result = Column(JSON, nullable=True)
