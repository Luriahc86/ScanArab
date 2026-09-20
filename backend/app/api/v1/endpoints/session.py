# Endpoint sesi perangkat. Sesi wajib dibuat lebih dulu karena scan_history dan
# quiz_attempt selalu merujuk ke session_id, dan bisa dipakai tanpa maupun dengan login.

from fastapi import APIRouter, Depends, HTTPException, status
from sqlalchemy.orm import Session as DBSession

from app.api.deps import get_optional_user
from app.core.database import get_db
from app.crud import crud_session
from app.models.user import User
from app.schemas.session import SessionCreateRequest, SessionOut
from app.utils.response import success_response

router = APIRouter()


@router.post("/session", status_code=status.HTTP_201_CREATED)
def create_device_session(
    payload: SessionCreateRequest,
    db: DBSession = Depends(get_db),
    current_user: User | None = Depends(get_optional_user)
):
    device_session = crud_session.create_session(
        db,
        user_id=current_user.id if current_user else None,
        device_info=payload.device_info
    )
    db.commit()
    db.refresh(device_session)

    data = SessionOut(
        session_id=str(device_session.session_id),
        user_id=device_session.user_id,
        device_info=device_session.device_info,
        created_at=device_session.created_at,
        expired_at=device_session.expired_at
    )

    return success_response("Session created", data.model_dump(mode="json"), code=201)


@router.get("/session/{session_id}")
def get_device_session(session_id: str, db: DBSession = Depends(get_db)):
    device_session = crud_session.get_active_session(db, session_id)

    if device_session is None:
        raise HTTPException(
            status_code=status.HTTP_404_NOT_FOUND,
            detail="Session tidak ditemukan atau sudah kedaluwarsa."
        )

    data = SessionOut(
        session_id=str(device_session.session_id),
        user_id=device_session.user_id,
        device_info=device_session.device_info,
        created_at=device_session.created_at,
        expired_at=device_session.expired_at
    )

    return success_response("Session is valid", data.model_dump(mode="json"))
