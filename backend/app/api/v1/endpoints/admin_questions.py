from typing import Optional

from fastapi import APIRouter, Depends, Query, status
from sqlalchemy.orm import Session as DBSession

from app.api.deps import ADMIN_ERRORS, get_current_admin
from app.core.database import get_db
from app.core.errors import AppError
from app.crud import crud_quiz
from app.models.quiz_question import QuizQuestion
from app.schemas.common import ApiResponse, Page, build_pagination, error_responses
from app.schemas.quiz_admin import (
    AdminQuizQuestionCreate,
    AdminQuizQuestionOut,
    AdminQuizQuestionUpdate,
)
from app.utils.response import success_response

router = APIRouter(
    prefix="/admin/questions",
    dependencies=[Depends(get_current_admin)],
)


def _serialize(question: QuizQuestion) -> dict:
    return AdminQuizQuestionOut.model_validate(question).model_dump(mode="json")


@router.get(
    "",
    response_model=ApiResponse[Page[AdminQuizQuestionOut]],
    summary="Daftar bank soal",
    responses=error_responses(*ADMIN_ERRORS),
)
def list_questions(
    page: int = Query(1, ge=1),
    limit: int = Query(20, ge=1, le=100),
    search: Optional[str] = Query(None, max_length=100),
    question_type: Optional[str] = Query(None, pattern="^(multiple_choice|matching_image)$"),
    is_active: Optional[bool] = Query(None),
    db: DBSession = Depends(get_db),
):
    items, total = crud_quiz.list_questions(
        db,
        search.strip() if search else None,
        question_type,
        is_active,
        page,
        limit,
    )
    data = Page[AdminQuizQuestionOut](
        items=[AdminQuizQuestionOut.model_validate(item) for item in items],
        pagination=build_pagination(page, limit, total),
    )
    return success_response("Daftar bank soal berhasil diambil", data.model_dump(mode="json"))


@router.get(
    "/{question_id}",
    response_model=ApiResponse[AdminQuizQuestionOut],
    summary="Detail bank soal",
    responses=error_responses("QUESTION_NOT_FOUND", *ADMIN_ERRORS),
)
def get_question(question_id: int, db: DBSession = Depends(get_db)):
    question = crud_quiz.get_question(db, question_id)
    if question is None:
        raise AppError("QUESTION_NOT_FOUND")
    return success_response("Detail bank soal", _serialize(question))


@router.post(
    "",
    status_code=status.HTTP_201_CREATED,
    response_model=ApiResponse[AdminQuizQuestionOut],
    summary="Tambah bank soal",
    responses=error_responses(*ADMIN_ERRORS),
)
def create_question(
    payload: AdminQuizQuestionCreate,
    db: DBSession = Depends(get_db),
):
    question = crud_quiz.create_question(
        db,
        question_type=payload.question_type,
        arabic_text=payload.arabic_text,
        indonesian_text=payload.indonesian_text,
        transliteration=payload.transliteration,
        options=payload.options,
        correct_answer=payload.correct_answer,
        image_url=payload.image_url,
    )
    db.commit()
    db.refresh(question)
    return success_response(
        "Bank soal berhasil dibuat",
        _serialize(question),
        code=status.HTTP_201_CREATED,
    )


@router.patch(
    "/{question_id}",
    response_model=ApiResponse[AdminQuizQuestionOut],
    summary="Ubah bank soal",
    responses=error_responses("QUESTION_NOT_FOUND", *ADMIN_ERRORS),
)
def update_question(
    question_id: int,
    payload: AdminQuizQuestionUpdate,
    db: DBSession = Depends(get_db),
):
    question = crud_quiz.get_question(db, question_id)
    if question is None:
        raise AppError("QUESTION_NOT_FOUND")

    fields = payload.model_dump(exclude_unset=True)
    merged = {
        "question_type": fields.get("question_type", question.question_type),
        "arabic_text": fields.get("arabic_text", question.arabic_text),
        "indonesian_text": fields.get("indonesian_text", question.indonesian_text),
        "transliteration": fields.get("transliteration", question.transliteration),
        "options": fields.get("options", question.options),
        "correct_answer": fields.get("correct_answer", question.correct_answer),
        "image_url": fields.get("image_url", question.image_url),
    }

    # Reuse the create contract so a partial update cannot leave an invalid question.
    AdminQuizQuestionCreate.model_validate(merged)
    crud_quiz.update_question(db, question, **fields)
    db.commit()
    db.refresh(question)
    return success_response("Bank soal berhasil diperbarui", _serialize(question))


@router.delete(
    "/{question_id}",
    response_model=ApiResponse[None],
    summary="Hapus bank soal",
    responses=error_responses("QUESTION_NOT_FOUND", *ADMIN_ERRORS),
)
def delete_question(question_id: int, db: DBSession = Depends(get_db)):
    question = crud_quiz.get_question(db, question_id)
    if question is None:
        raise AppError("QUESTION_NOT_FOUND")

    crud_quiz.delete_question(db, question)
    db.commit()
    return success_response("Bank soal berhasil dihapus")
