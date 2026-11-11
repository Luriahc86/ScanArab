# Operasi database untuk tabel quiz_attempt: menyimpan jawaban kuis dan menghitung
# ringkasan jumlah jawaban serta jawaban benar milik satu user/sesi.

from datetime import datetime
from typing import Optional

from sqlalchemy import func
from sqlalchemy.orm import Session as DBSession

from app.models.quiz_attempt import QuizAttempt


def create_attempt(
    db: DBSession,
    session_id,
    question_type: str,
    selected_answer: str,
    correct_answer: str,
    is_correct: bool
) -> QuizAttempt:
    attempt = QuizAttempt(
        session_id=session_id,
        question_type=question_type,
        selected_answer=selected_answer,
        correct_answer=correct_answer,
        is_correct=is_correct
    )
    db.add(attempt)
    return attempt


def count_answers(db: DBSession, owner_filter, since: Optional[datetime] = None) -> tuple[int, int]:
    """Mengembalikan (jumlah jawaban, jumlah jawaban benar)."""
    query = db.query(
        func.count(QuizAttempt.id),
        func.count(QuizAttempt.id).filter(QuizAttempt.is_correct.is_(True)),
    ).filter(owner_filter)

    if since is not None:
        query = query.filter(QuizAttempt.answered_at >= since)

    answered, correct = query.one()
    return answered or 0, correct or 0


def recent_results(db: DBSession, owner_filter, limit: int, question_types: tuple[str, ...] | None = None) -> list[bool]:
    query = db.query(QuizAttempt.is_correct).filter(owner_filter)
    if question_types is not None:
        query = query.filter(QuizAttempt.question_type.in_(question_types))
    rows = (
        query
        .order_by(QuizAttempt.answered_at.desc(), QuizAttempt.id.desc())
        .limit(limit)
        .all()
    )
    return [row[0] for row in rows]
