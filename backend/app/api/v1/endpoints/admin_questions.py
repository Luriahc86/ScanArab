# Endpoint dashboard admin untuk bank soal kuis: daftar, detail, tambah, ubah, hapus, dan
# unggah gambar soal Matching. Semua endpoint hanya bisa dipakai akun dengan role "admin".
#
# [FE] Halaman Manajemen Soal:
#      - GET /admin/questions?type=multiple_choice|matching_image -> isi tab. data.summary
#        berisi total gabungan kedua jenis (bukan total satu halaman) beserta batas 40/70.
#      - Tambah soal ke-71 ditolak dengan 409 QUESTION_BANK_FULL. Angka 40 hanya target
#        minimum untuk ditampilkan, tidak memblokir apa pun.
#      - Matching Gambar: POST soal dulu, lalu PUT /admin/questions/{id}/image (multipart,
#        field "image", JPG/PNG/WEBP, maks MAX_UPLOAD_MB). Unggah ulang mengganti gambar lama.
#        Soal Matching tanpa gambar tidak ikut muncul di kuis.
#      - DELETE menghapus soal permanen beserta gambarnya.

from typing import Optional

from fastapi import APIRouter, Depends, File, Query, Request, UploadFile, status
from sqlalchemy.orm import Session as DBSession

from app.api.deps import ADMIN_ERRORS, get_current_admin
from app.core.config import settings
from app.core.errors import AppError
from app.core.database import get_db
from app.crud import crud_question
from app.models.quiz_question import QuizQuestion
from app.schemas.common import ApiResponse, build_pagination, error_responses
from app.schemas.question import (
    MAX_QUESTIONS,
    QuestionBankSummary,
    QuestionCreate,
    QuestionOut,
    QuestionPage,
    QuestionType,
    QuestionUpdate,
)
from app.services import question_image_service as images
from app.services.image_service import is_valid_image
from app.utils.response import success_response

router = APIRouter(prefix="/admin/questions", dependencies=[Depends(get_current_admin)])


def _get_question(db: DBSession, question_id: int) -> QuizQuestion:
    question = crud_question.get_by_id(db, question_id)
    if question is None:
        raise AppError("QUESTION_NOT_FOUND")
    return question


def _out(request: Request, question: QuizQuestion) -> dict:
    return QuestionOut(
        id=question.id,
        type=question.type,
        arabic=question.arabic,
        meaning=question.meaning,
        transliteration=question.transliteration,
        image_url=images.image_url(request, question.image_path),
        created_at=question.created_at,
        updated_at=question.updated_at,
    ).model_dump(mode="json")


def _summary(db: DBSession) -> QuestionBankSummary:
    counts = crud_question.count_by_type(db)
    return QuestionBankSummary(
        total_questions=sum(counts.values()),
        multiple_choice=counts.get("multiple_choice", 0),
        matching_image=counts.get("matching_image", 0),
    )


@router.get(
    "",
    response_model=ApiResponse[QuestionPage],
    summary="Daftar bank soal (terbaru dulu) + jumlah gabungan",
    responses=error_responses(*ADMIN_ERRORS),
)
def list_questions(
    request: Request,
    type: Optional[QuestionType] = Query(None, description="Kosongkan untuk semua jenis"),
    search: Optional[str] = Query(None, max_length=100, description="Cari tulisan Arab/arti/transliterasi"),
    page: int = Query(1, ge=1),
    limit: int = Query(20, ge=1, le=100),
    db: DBSession = Depends(get_db),
):
    items, total = crud_question.list_questions(db, type, search.strip() if search else None, page, limit)
    data = {
        "items": [_out(request, q) for q in items],
        "pagination": build_pagination(page, limit, total).model_dump(),
        "summary": _summary(db).model_dump(),
    }
    return success_response("Daftar soal berhasil diambil", data)


@router.get(
    "/{question_id}",
    response_model=ApiResponse[QuestionOut],
    summary="Detail satu soal",
    responses=error_responses("QUESTION_NOT_FOUND", *ADMIN_ERRORS),
)
def get_question(question_id: int, request: Request, db: DBSession = Depends(get_db)):
    return success_response("Detail soal", _out(request, _get_question(db, question_id)))


@router.post(
    "",
    status_code=status.HTTP_201_CREATED,
    response_model=ApiResponse[QuestionOut],
    summary="Tambah soal baru",
    responses=error_responses("QUESTION_BANK_FULL", *ADMIN_ERRORS),
)
def create_question(payload: QuestionCreate, request: Request, db: DBSession = Depends(get_db)):
    # ponytail: hitung-lalu-insert tanpa kunci; dua admin menambah bersamaan di soal ke-70
    #           bisa tembus 71. Pakai SELECT ... FOR UPDATE kalau admin lebih dari satu.
    if _summary(db).total_questions >= MAX_QUESTIONS:
        raise AppError("QUESTION_BANK_FULL")

    question = QuizQuestion(
        type=payload.type,
        arabic=payload.arabic,
        meaning=(payload.meaning or "").strip() or None,
        transliteration=(payload.transliteration or "").strip() or None,
    )
    db.add(question)
    db.commit()
    db.refresh(question)
    return success_response("Soal berhasil dibuat", _out(request, question), code=201)


@router.patch(
    "/{question_id}",
    response_model=ApiResponse[QuestionOut],
    summary="Ubah teks soal (gambar tidak berubah)",
    responses=error_responses("QUESTION_NOT_FOUND", *ADMIN_ERRORS),
)
def update_question(question_id: int, payload: QuestionUpdate, request: Request, db: DBSession = Depends(get_db)):
    question = _get_question(db, question_id)

    if payload.arabic is not None:
        question.arabic = payload.arabic
    if payload.meaning is not None:
        question.meaning = payload.meaning.strip()
    if payload.transliteration is not None:
        question.transliteration = payload.transliteration.strip() or None

    db.commit()
    db.refresh(question)
    return success_response("Soal berhasil diperbarui", _out(request, question))


@router.delete(
    "/{question_id}",
    response_model=ApiResponse[QuestionOut],
    summary="Hapus soal permanen beserta gambarnya",
    responses=error_responses("QUESTION_NOT_FOUND", *ADMIN_ERRORS),
)
def delete_question(question_id: int, request: Request, db: DBSession = Depends(get_db)):
    question = _get_question(db, question_id)
    data = _out(request, question)
    image_path = question.image_path

    db.delete(question)
    db.commit()
    images.delete_image(image_path)
    return success_response("Soal berhasil dihapus", data)


@router.put(
    "/{question_id}/image",
    response_model=ApiResponse[QuestionOut],
    summary="Unggah/ganti gambar soal Matching",
    responses=error_responses(
        "QUESTION_NOT_FOUND", "QUESTION_IMAGE_NOT_ALLOWED", "INVALID_IMAGE", "IMAGE_TOO_LARGE", *ADMIN_ERRORS
    ),
)
async def upload_question_image(
    question_id: int,
    request: Request,
    image: UploadFile = File(..., description="Gambar JPG/PNG/WEBP"),
    db: DBSession = Depends(get_db),
):
    question = _get_question(db, question_id)
    if question.type != "matching_image":
        raise AppError("QUESTION_IMAGE_NOT_ALLOWED")

    if not (image.content_type or "").startswith("image/"):
        raise AppError("INVALID_IMAGE")
    image_bytes = await image.read()
    if len(image_bytes) > settings.MAX_UPLOAD_MB * 1024 * 1024:
        raise AppError("IMAGE_TOO_LARGE", message=f"Ukuran gambar maksimal {settings.MAX_UPLOAD_MB} MB.")
    if not is_valid_image(image_bytes):
        raise AppError("INVALID_IMAGE")

    old_path = question.image_path
    new_path = images.save_image(question.id, image_bytes)
    question.image_path = new_path
    try:
        db.commit()
    except Exception:
        images.delete_image(new_path)
        raise
    # File lama baru dihapus setelah path baru tersimpan, supaya soal tidak pernah tanpa gambar.
    images.delete_image(old_path)

    db.refresh(question)
    return success_response("Gambar soal berhasil disimpan", _out(request, question))
