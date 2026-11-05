# Operasi database untuk tabel quiz_question (bank soal admin).

from typing import Optional

from sqlalchemy import func, or_
from sqlalchemy.orm import Session as DBSession

from app.models.quiz_question import QuizQuestion


def get_by_id(db: DBSession, question_id: int) -> Optional[QuizQuestion]:
    return db.get(QuizQuestion, question_id)


def get_by_ids(db: DBSession, question_ids: list[int]) -> dict[int, QuizQuestion]:
    rows = db.query(QuizQuestion).filter(QuizQuestion.id.in_(question_ids)).all()
    return {question.id: question for question in rows}


def count_by_type(db: DBSession) -> dict[str, int]:
    rows = db.query(QuizQuestion.type, func.count(QuizQuestion.id)).group_by(QuizQuestion.type).all()
    return dict(rows)


def list_questions(
    db: DBSession,
    question_type: Optional[str],
    search: Optional[str],
    page: int,
    limit: int,
) -> tuple[list[QuizQuestion], int]:
    query = db.query(QuizQuestion)

    if question_type:
        query = query.filter(QuizQuestion.type == question_type)

    if search:
        pattern = f"%{search}%"
        query = query.filter(or_(
            QuizQuestion.arabic.ilike(pattern),
            QuizQuestion.meaning.ilike(pattern),
            QuizQuestion.transliteration.ilike(pattern),
        ))

    total = query.count()
    items = (
        query.order_by(QuizQuestion.created_at.desc(), QuizQuestion.id.desc())
        .offset((page - 1) * limit)
        .limit(limit)
        .all()
    )
    return items, total


def multiple_choice_pool(db: DBSession) -> list[QuizQuestion]:
    return db.query(QuizQuestion).filter(QuizQuestion.type == "multiple_choice").all()


def matching_pool(db: DBSession) -> list[QuizQuestion]:
    return (
        db.query(QuizQuestion)
        .filter(QuizQuestion.type == "matching_image", QuizQuestion.image_path.is_not(None))
        .all()
    )
