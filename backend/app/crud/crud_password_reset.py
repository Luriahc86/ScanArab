# Operasi database untuk tabel password_reset_tokens: menerbitkan token sekali pakai,
# mencari token yang masih berlaku, menandainya terpakai, dan membatalkan token lama.

from datetime import datetime, timedelta
from typing import Optional

from sqlalchemy.orm import Session as DBSession

from app.core.config import settings
from app.core.security import hash_reset_token
from app.models.password_reset import PasswordResetToken


def invalidate_for_user(db: DBSession, user_id: int) -> int:
    now = datetime.utcnow()
    affected = (
        db.query(PasswordResetToken)
        .filter(
            PasswordResetToken.user_id == user_id,
            PasswordResetToken.used_at.is_(None),
            PasswordResetToken.expires_at > now
        )
        .update({PasswordResetToken.used_at: now}, synchronize_session=False)
    )
    db.flush()
    return affected


def create_token(db: DBSession, user_id: int, raw_token: str) -> PasswordResetToken:
    invalidate_for_user(db, user_id)

    reset_token = PasswordResetToken(
        user_id=user_id,
        token_hash=hash_reset_token(raw_token),
        expires_at=datetime.utcnow() + timedelta(minutes=settings.RESET_TOKEN_EXPIRE_MINUTES)
    )
    db.add(reset_token)
    db.flush()
    return reset_token


def get_valid_token(db: DBSession, raw_token: str) -> Optional[PasswordResetToken]:
    reset_token = (
        db.query(PasswordResetToken)
        .filter(PasswordResetToken.token_hash == hash_reset_token(raw_token))
        .one_or_none()
    )

    if reset_token is None:
        return None

    if reset_token.used_at is not None:
        return None

    if reset_token.expires_at < datetime.utcnow():
        return None

    return reset_token


def mark_used(db: DBSession, reset_token: PasswordResetToken) -> PasswordResetToken:
    reset_token.used_at = datetime.utcnow()
    db.flush()
    return reset_token


def purge_expired(db: DBSession) -> int:
    removed = (
        db.query(PasswordResetToken)
        .filter(PasswordResetToken.expires_at < datetime.utcnow())
        .delete(synchronize_session=False)
    )
    db.flush()
    return removed
