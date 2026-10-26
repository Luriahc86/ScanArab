# Endpoint dashboard admin untuk mengelola akun user: daftar, detail, tambah, ubah, dan
# nonaktifkan. Semua endpoint hanya bisa dipakai akun dengan role "admin".
#
# [FE] Admin login lewat POST /auth/login yang sama dengan user biasa. Kalau
#      data.user.role == "admin", arahkan ke dashboard admin.
# [FE] DELETE tidak menghapus data, hanya menonaktifkan akun (is_active=false), sehingga
#      riwayat belajarnya tetap tersimpan. Untuk mengaktifkan kembali:
#      PATCH /admin/users/{id} dengan body {"is_active": true}.
# [FE] Akun admin (termasuk akun sendiri) tidak bisa diubah atau dinonaktifkan dari
#      dashboard -> error ADMIN_ACCOUNT_LOCKED. Sembunyikan tombol edit/hapus untuk
#      baris yang role-nya "admin".

from typing import Optional

from fastapi import APIRouter, Depends, Query, status
from sqlalchemy.orm import Session as DBSession

from app.api.deps import ADMIN_ERRORS, get_current_admin
from app.core.database import get_db
from app.core.errors import AppError
from app.crud import crud_password_reset, crud_session, crud_user
from app.models.user import User
from app.schemas.admin import AdminUserCreate, AdminUserUpdate
from app.schemas.common import ApiResponse, Page, build_pagination, error_responses
from app.schemas.user import UserOut
from app.utils.response import success_response

router = APIRouter(prefix="/admin/users", dependencies=[Depends(get_current_admin)])


def _get_user(db: DBSession, user_id: int) -> User:
    user = crud_user.get_by_id(db, user_id)
    if user is None:
        raise AppError("USER_NOT_FOUND")
    return user


def _get_editable_user(db: DBSession, user_id: int) -> User:
    user = _get_user(db, user_id)
    if user.role == "admin":
        raise AppError("ADMIN_ACCOUNT_LOCKED")
    return user


def _sign_out_everywhere(db: DBSession, user: User) -> None:
    crud_session.revoke_user_sessions(db, user.id)
    crud_password_reset.invalidate_for_user(db, user.id)


@router.get(
    "",
    response_model=ApiResponse[Page[UserOut]],
    summary="Daftar akun (terbaru dulu)",
    responses=error_responses(*ADMIN_ERRORS),
)
def list_users(
    page: int = Query(1, ge=1),
    limit: int = Query(20, ge=1, le=100),
    search: Optional[str] = Query(None, max_length=100, description="Cari email/username/nama"),
    is_active: Optional[bool] = Query(None, description="Kosongkan untuk menampilkan semua"),
    db: DBSession = Depends(get_db),
):
    items, total = crud_user.list_users(
        db,
        search.strip() if search else None,
        is_active,
        page,
        limit,
    )

    data = Page[UserOut](
        items=[UserOut.model_validate(user) for user in items],
        pagination=build_pagination(page, limit, total),
    )
    return success_response("Daftar akun berhasil diambil", data.model_dump(mode="json"))


@router.get(
    "/{user_id}",
    response_model=ApiResponse[UserOut],
    summary="Detail satu akun",
    responses=error_responses("USER_NOT_FOUND", *ADMIN_ERRORS),
)
def get_user(user_id: int, db: DBSession = Depends(get_db)):
    data = UserOut.model_validate(_get_user(db, user_id))
    return success_response("Detail akun", data.model_dump(mode="json"))


@router.post(
    "",
    status_code=status.HTTP_201_CREATED,
    response_model=ApiResponse[UserOut],
    summary="Tambah akun user baru",
    responses=error_responses("EMAIL_TAKEN", "USERNAME_TAKEN", *ADMIN_ERRORS),
)
def create_user(payload: AdminUserCreate, db: DBSession = Depends(get_db)):
    if crud_user.get_by_email(db, payload.email):
        raise AppError("EMAIL_TAKEN")

    if crud_user.get_by_username(db, payload.username):
        raise AppError("USERNAME_TAKEN")

    user = crud_user.create_user(
        db,
        email=payload.email,
        username=payload.username,
        password=payload.password,
        full_name=payload.full_name
    )
    db.commit()
    db.refresh(user)

    data = UserOut.model_validate(user)
    return success_response("Akun berhasil dibuat", data.model_dump(mode="json"), code=201)


@router.patch(
    "/{user_id}",
    response_model=ApiResponse[UserOut],
    summary="Ubah data akun, reset password, atau aktifkan kembali",
    responses=error_responses(
        "USER_NOT_FOUND", "ADMIN_ACCOUNT_LOCKED", "EMAIL_TAKEN", "USERNAME_TAKEN", *ADMIN_ERRORS
    ),
)
def update_user(user_id: int, payload: AdminUserUpdate, db: DBSession = Depends(get_db)):
    user = _get_editable_user(db, user_id)

    if payload.email is not None:
        existing = crud_user.get_by_email(db, payload.email)
        if existing is not None and existing.id != user.id:
            raise AppError("EMAIL_TAKEN")
        user.email = payload.email.lower()

    if payload.username is not None:
        existing = crud_user.get_by_username(db, payload.username)
        if existing is not None and existing.id != user.id:
            raise AppError("USERNAME_TAKEN")

    crud_user.update_profile(db, user, full_name=payload.full_name, username=payload.username)

    if payload.password is not None:
        crud_user.update_password(db, user, payload.password)
        _sign_out_everywhere(db, user)

    if payload.is_active is not None:
        user.is_active = payload.is_active

    db.commit()
    db.refresh(user)

    data = UserOut.model_validate(user)
    return success_response("Akun berhasil diperbarui", data.model_dump(mode="json"))


@router.delete(
    "/{user_id}",
    response_model=ApiResponse[UserOut],
    summary="Nonaktifkan akun (data tidak dihapus)",
    responses=error_responses("USER_NOT_FOUND", "ADMIN_ACCOUNT_LOCKED", *ADMIN_ERRORS),
)
def deactivate_user(user_id: int, db: DBSession = Depends(get_db)):
    user = _get_editable_user(db, user_id)

    user.is_active = False
    # Supaya saat diaktifkan kembali nanti, user wajib login ulang.
    _sign_out_everywhere(db, user)
    db.commit()
    db.refresh(user)

    data = UserOut.model_validate(user)
    return success_response("Akun berhasil dinonaktifkan", data.model_dump(mode="json"))
