# Endpoint sesi perangkat. Sesi wajib dibuat lebih dulu karena scan_history dan
# quiz_attempt selalu merujuk ke session_id, dan bisa dipakai tanpa maupun dengan login.
#
# [FE] User yang LOGIN tidak perlu memanggil POST /session: register/login sudah
#      membuatkan sesi dan token otomatis terikat ke sesi itu. POST /session hanya untuk
#      mode tamu (belum login). Simpan session_id-nya, lalu kirim sebagai ?session_id=...
#      ke /history, /quiz, /stats, dan sebagai form field session_id ke /recognize.
#      Saat app dibuka, cek GET /session/{id}; kalau 404 SESSION_NOT_FOUND, buat sesi baru.

from fastapi import APIRouter, Depends, status
from sqlalchemy.orm import Session as DBSession

from app.api.deps import get_optional_user
from app.core.database import get_db
from app.core.errors import AppError
from app.crud import crud_session
from app.models.session import Session as DeviceSession
from app.models.user import User
from app.schemas.common import ApiResponse, error_responses
from app.schemas.session import SessionCreateRequest, SessionOut
from app.utils.response import success_response

router = APIRouter()


def _session_out(device_session: DeviceSession) -> dict:
    data = SessionOut(
        session_id=str(device_session.session_id),
        user_id=device_session.user_id,
        device_info=device_session.device_info,
        created_at=device_session.created_at,
        expired_at=device_session.expired_at
    )
    return data.model_dump(mode="json")


@router.post(
    "/session",
    status_code=status.HTTP_201_CREATED,
    response_model=ApiResponse[SessionOut],
    summary="Buat sesi perangkat (mode tamu)",
    responses=error_responses(),
)
def create_device_session(
    payload: SessionCreateRequest | None = None,
    db: DBSession = Depends(get_db),
    current_user: User | None = Depends(get_optional_user)
):
    # Body boleh kosong; device_info hanya pelengkap.
    device_session = crud_session.create_session(
        db,
        user_id=current_user.id if current_user else None,
        device_info=payload.device_info if payload else None
    )
    db.commit()
    db.refresh(device_session)

    return success_response("Sesi berhasil dibuat", _session_out(device_session), code=201)


@router.get(
    "/session/{session_id}",
    response_model=ApiResponse[SessionOut],
    summary="Cek apakah sesi masih berlaku",
    responses=error_responses("SESSION_NOT_FOUND"),
)
def get_device_session(session_id: str, db: DBSession = Depends(get_db)):
    device_session = crud_session.get_active_session(db, session_id)

    if device_session is None:
        raise AppError("SESSION_NOT_FOUND")

    return success_response("Sesi masih berlaku", _session_out(device_session))
