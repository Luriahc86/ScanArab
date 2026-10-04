# Endpoint riwayat scan milik user yang login (gabungan semua HP-nya) atau milik sesi
# tamu. Data diisi otomatis oleh POST /recognize setiap kali scan berhasil.
#
# [FE] Layar Riwayat: GET /history?page=1&limit=20&search=buku
#      - "search" mencocokkan tulisan Arab, arti, maupun transliterasi.
#      - Pakai pagination.total_pages untuk tahu kapan berhenti memuat halaman berikutnya.
#      - data.items kosong = tampilkan "Belum ada riwayat".
#      Layar Detail Kosa Kata: GET /history/{id}.
#      Foto hasil scan TIDAK disimpan di server; kalau mau menampilkan foto di riwayat,
#      simpan file/URI-nya di HP dan cocokkan dengan "id" dari respons /recognize (scan_id).
#      Tombol "Dengarkan" bisa memakai TextToSpeech bawaan Android dengan teks "harakat"
#      dan Locale("ar"), jadi tidak butuh endpoint backend.

from typing import Optional

from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session as DBSession

from app.api.deps import SCOPE_ERRORS, Scope, get_scope
from app.core.database import get_db
from app.core.errors import AppError
from app.crud import crud_history
from app.models.scan_history import ScanHistory
from app.schemas.common import ApiResponse, Page, build_pagination, error_responses
from app.schemas.history import DeletedOut, HistoryItemOut
from app.utils.response import success_response

router = APIRouter()


def _get_owned_scan(db: DBSession, scan_id: int, scope: Scope) -> ScanHistory:
    scan = crud_history.get_scan(db, scan_id, scope.filter(ScanHistory.session_id))
    if scan is None:
        raise AppError("HISTORY_NOT_FOUND")
    return scan


@router.get(
    "/history",
    response_model=ApiResponse[Page[HistoryItemOut]],
    summary="Daftar riwayat scan (terbaru dulu)",
    responses=error_responses(*SCOPE_ERRORS),
)
def get_history(
    page: int = Query(1, ge=1),
    limit: int = Query(20, ge=1, le=100),
    search: Optional[str] = Query(None, max_length=100, description="Cari kata Arab/arti/transliterasi"),
    scope: Scope = Depends(get_scope),
    db: DBSession = Depends(get_db),
):
    items, total = crud_history.list_scans(
        db,
        scope.filter(ScanHistory.session_id),
        search.strip() if search else None,
        page,
        limit,
    )

    data = Page[HistoryItemOut](
        items=[HistoryItemOut.from_model(scan) for scan in items],
        pagination=build_pagination(page, limit, total),
    )
    return success_response("Riwayat berhasil diambil", data.model_dump(mode="json"))


@router.get(
    "/history/{scan_id}",
    response_model=ApiResponse[HistoryItemOut],
    summary="Detail satu riwayat scan",
    responses=error_responses("HISTORY_NOT_FOUND", *SCOPE_ERRORS),
)
def get_history_detail(
    scan_id: int,
    scope: Scope = Depends(get_scope),
    db: DBSession = Depends(get_db),
):
    scan = _get_owned_scan(db, scan_id, scope)
    data = HistoryItemOut.from_model(scan)
    return success_response("Detail riwayat", data.model_dump(mode="json"))


@router.delete(
    "/history/{scan_id}",
    response_model=ApiResponse[DeletedOut],
    summary="Hapus satu riwayat scan",
    responses=error_responses("HISTORY_NOT_FOUND", *SCOPE_ERRORS),
)
def delete_history(
    scan_id: int,
    scope: Scope = Depends(get_scope),
    db: DBSession = Depends(get_db),
):
    # Kata di kamus vocab_cache tidak ikut terhapus karena kamus dipakai bersama semua user.
    scan = _get_owned_scan(db, scan_id, scope)
    crud_history.delete_scan(db, scan)
    db.commit()
    return success_response("Riwayat berhasil dihapus", {"id": scan_id})
