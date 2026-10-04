# Operasi database untuk tabel sessions: membuat sesi perangkat baru, mengambil sesi
# yang masih berlaku berdasarkan UUID, mengakhiri sesi, dan membuat filter "data milik
# siapa" yang dipakai riwayat, kuis, dan statistik.

import uuid
from datetime import datetime, timedelta
from typing import Optional

from sqlalchemy import select
from sqlalchemy.orm import Session as DBSession

from app.core.config import settings
from app.models.session import Session as DeviceSession


def create_session(
    db: DBSession,
    user_id: Optional[int] = None,
    device_info: Optional[str] = None
) -> DeviceSession:
    device_session = DeviceSession(
        user_id=user_id,
        device_info=device_info,
        expired_at=datetime.utcnow() + timedelta(days=settings.SESSION_EXPIRE_DAYS)
    )
    db.add(device_session)
    db.flush()
    return device_session


def get_active_session(db: DBSession, session_id: str) -> Optional[DeviceSession]:
    try:
        session_uuid = uuid.UUID(str(session_id))
    except (ValueError, AttributeError, TypeError):
        return None

    device_session = (
        db.query(DeviceSession)
        .filter(DeviceSession.session_id == session_uuid)
        .one_or_none()
    )

    if device_session is None:
        return None

    if device_session.expired_at is not None and device_session.expired_at < datetime.utcnow():
        return None

    return device_session


def revoke_user_sessions(db: DBSession, user_id: int) -> int:
    now = datetime.utcnow()
    affected = (
        db.query(DeviceSession)
        .filter(
            DeviceSession.user_id == user_id,
            (DeviceSession.expired_at.is_(None)) | (DeviceSession.expired_at > now)
        )
        .update({DeviceSession.expired_at: now}, synchronize_session=False)
    )
    db.flush()
    return affected


def revoke_session(db: DBSession, device_session: DeviceSession) -> DeviceSession:
    device_session.expired_at = datetime.utcnow()
    db.flush()
    return device_session


def owned_by(session_column, user_id: Optional[int], session_id):
    """
    Filter untuk tabel yang punya kolom session_id (scan_history, quiz_attempt).
    User yang login melihat data dari SEMUA sesinya (semua HP, termasuk sesi yang sudah
    logout); tamu hanya melihat data sesi miliknya sendiri.
    """
    if user_id is not None:
        return session_column.in_(
            select(DeviceSession.session_id).where(DeviceSession.user_id == user_id)
        )
    return session_column == session_id
