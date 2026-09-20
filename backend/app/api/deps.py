# Dependency bersama untuk endpoint: membaca token Bearer, memastikan token belum
# dibatalkan oleh perubahan password, lalu menyediakan objek user yang sedang login.

from typing import Optional

from fastapi import Depends, HTTPException, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from sqlalchemy.orm import Session as DBSession

from app.core.database import get_db
from app.core.security import decode_access_token, to_epoch_utc
from app.crud import crud_user
from app.models.user import User

bearer_scheme = HTTPBearer(auto_error=False)


def _resolve_user(
    credentials: Optional[HTTPAuthorizationCredentials],
    db: DBSession
) -> Optional[User]:
    if credentials is None:
        return None

    payload = decode_access_token(credentials.credentials)
    if payload is None:
        return None

    try:
        user_id = int(payload["sub"])
    except (KeyError, TypeError, ValueError):
        return None

    user = crud_user.get_by_id(db, user_id)
    if user is None:
        return None

    issued_at = payload.get("iat")
    if user.password_changed_at is not None and issued_at is not None:
        if int(issued_at) < to_epoch_utc(user.password_changed_at):
            return None

    return user


def get_optional_user(
    credentials: Optional[HTTPAuthorizationCredentials] = Depends(bearer_scheme),
    db: DBSession = Depends(get_db)
) -> Optional[User]:
    user = _resolve_user(credentials, db)
    if user is None or not user.is_active:
        return None
    return user


def get_current_user(
    credentials: Optional[HTTPAuthorizationCredentials] = Depends(bearer_scheme),
    db: DBSession = Depends(get_db)
) -> User:
    user = _resolve_user(credentials, db)

    if user is None:
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Token tidak valid atau sudah kedaluwarsa.",
            headers={"WWW-Authenticate": "Bearer"}
        )

    if not user.is_active:
        raise HTTPException(
            status_code=status.HTTP_403_FORBIDDEN,
            detail="Akun sedang tidak aktif."
        )

    return user
