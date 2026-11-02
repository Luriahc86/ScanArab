# Operasi database untuk tabel quiz_attempt: menyimpan jawaban kuis dan menghitung
# ringkasan jumlah jawaban serta jawaban benar milik satu user/sesi.

from datetime import datetime
from typing import Optional

from sqlalchemy import func, or_
from sqlalchemy.orm import Session as DBSession

from app.models.quiz_attempt import QuizAttempt
from app.models.quiz_question import QuizQuestion


def get_question(db: DBSession, question_id: int) -> Optional[QuizQuestion]:
    return db.query(QuizQuestion).filter(QuizQuestion.id == question_id).one_or_none()


def create_question(db: DBSession, **fields) -> QuizQuestion:
    question = QuizQuestion(**fields)
    db.add(question)
    db.flush()
    return question


def update_question(db: DBSession, question: QuizQuestion, **fields) -> QuizQuestion:
    for field, value in fields.items():
        setattr(question, field, value)
    db.flush()
    return question


def delete_question(db: DBSession, question: QuizQuestion) -> None:
    db.delete(question)
    db.flush()


def list_questions(
    db: DBSession,
    search: Optional[str],
    question_type: Optional[str],
    is_active: Optional[bool],
    page: int,
    limit: int,
) -> tuple[list[QuizQuestion], int]:
    query = db.query(QuizQuestion)

    if search:
        pattern = f"%{search}%"
        query = query.filter(or_(
            QuizQuestion.arabic_text.ilike(pattern),
            QuizQuestion.indonesian_text.ilike(pattern),
            QuizQuestion.transliteration.ilike(pattern),
        ))
    if question_type:
        query = query.filter(QuizQuestion.question_type == question_type)
    if is_active is not None:
        query = query.filter(QuizQuestion.is_active == is_active)

    total = query.count()
    items = (
        query.order_by(QuizQuestion.id.desc())
        .offset((page - 1) * limit)
        .limit(limit)
        .all()
    )
    return items, total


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


def recent_results(db: DBSession, owner_filter, limit: int) -> list[bool]:
    rows = (
        db.query(QuizAttempt.is_correct)
        .filter(owner_filter)
        .order_by(QuizAttempt.answered_at.desc(), QuizAttempt.id.desc())
        .limit(limit)
        .all()
    )
    return [row[0] for row in rows]
