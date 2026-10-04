# Endpoint kamus kosakata bersama (tabel vocab_cache) untuk menu "Kosa Kata" di Home.
# Kamus berisi data awal dari seed_vocabulary.json ditambah setiap kata baru yang berhasil
# di-scan dan diterjemahkan. Bisa diakses tanpa login.
#
# [FE] GET /vocabulary?page=1&limit=20&search=buku untuk daftar, GET /vocabulary/{word_id}
#      untuk detail. Bentuk datanya sama dengan objek "vocab" di /history, jadi data class
#      Kotlin-nya bisa dipakai ulang.

from typing import Optional

from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session as DBSession

from app.core.database import get_db
from app.core.errors import AppError
from app.crud import crud_vocabulary
from app.schemas.common import ApiResponse, Page, build_pagination, error_responses
from app.schemas.vocabulary import VocabDetailOut, VocabOut
from app.utils.response import success_response

router = APIRouter()


@router.get(
    "/vocabulary",
    response_model=ApiResponse[Page[VocabOut]],
    summary="Daftar kosakata di kamus",
    responses=error_responses(),
)
def list_vocabulary(
    page: int = Query(1, ge=1),
    limit: int = Query(20, ge=1, le=100),
    search: Optional[str] = Query(None, max_length=100, description="Cari kata Arab/arti/transliterasi"),
    db: DBSession = Depends(get_db),
):
    items, total = crud_vocabulary.list_words(db, search.strip() if search else None, page, limit)
    data = Page[VocabOut](
        items=[VocabOut.from_model(vocab) for vocab in items],
        pagination=build_pagination(page, limit, total),
    )
    return success_response("Daftar kosakata", data.model_dump(mode="json"))


@router.get(
    "/vocabulary/{word_id}",
    response_model=ApiResponse[VocabDetailOut],
    summary="Detail satu kosakata",
    responses=error_responses("VOCAB_NOT_FOUND"),
)
def get_vocabulary(word_id: int, db: DBSession = Depends(get_db)):
    vocab = crud_vocabulary.get_by_id(db, word_id)
    if vocab is None:
        raise AppError("VOCAB_NOT_FOUND")

    data = VocabDetailOut(**VocabOut.from_model(vocab).model_dump(), hit_count=vocab.hit_count)
    return success_response("Detail kosakata", data.model_dump(mode="json"))
