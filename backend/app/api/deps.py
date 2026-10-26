# Dependency bersama untuk endpoint: membaca token Bearer, memastikan token belum
# dibatalkan oleh perubahan password maupun logout, lalu menyediakan objek user yang
# sedang login beserta sesi perangkatnya. Juga menentukan "scope" data (milik user yang
# login, atau milik sesi tamu) untuk endpoint riwayat, kuis, dan statistik.
#
# [FE] Cara mengenalkan diri ke endpoint yang butuh identitas (history, quiz, stats):
#      - Sudah login  -> kirim header  Authorization: Bearer <access_token>  saja.
#      - Mode tamu    -> kirim query   ?session_id=<id dari POST /session>.
#      Kalau token dikirim tapi sudah tidak berlaku, server membalas 401 TOKEN_INVALID
#      (bukan diam-diam jadi tamu), jadi FE cukup arahkan user ke layar login.

from dataclasses import dataclass
from typing import Optional

from fastapi import Depends, Query
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from sqlalchemy.orm import Session as DBSession

from app.core.database import get_db
from app.core.errors import AppError
from app.core.security import decode_access_token, password_stamp
from app.crud import crud_session, crud_user
from app.models.session import Session as DeviceSession
from app.models.user import User

bearer_scheme = HTTPBearer(auto_error=False)

SESSION_ID_QUERY = Query(
    None,
    description="Khusus mode tamu (tanpa login): session_id dari POST /session. "
                "Diabaikan bila header Authorization dikirim."
)


@dataclass
class AuthContext:
    user: User
    session: DeviceSession


@dataclass
class Scope:
    """Pemilik data: user yang login (semua sesinya) atau satu sesi tamu."""
    user: Optional[User]
    session: DeviceSession  # sesi aktif, dipakai saat menulis data baru

    @property
    def user_id(self) -> Optional[int]:
        return self.user.id if self.user else None

    def filter(self, session_column):
        return crud_session.owned_by(session_column, self.user_id, self.session.session_id)


def _resolve_auth(
    credentials: Optional[HTTPAuthorizationCredentials],
    db: DBSession
) -> Optional[AuthContext]:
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

    if payload.get("pct") != password_stamp(user.password_changed_at):
        return None

    device_session = crud_session.get_active_session(db, payload["sid"])
    if device_session is None or device_session.user_id != user.id:
        return None

    return AuthContext(user=user, session=device_session)


def get_optional_auth(
    credentials: Optional[HTTPAuthorizationCredentials] = Depends(bearer_scheme),
    db: DBSession = Depends(get_db)
) -> Optional[AuthContext]:
    auth = _resolve_auth(credentials, db)
    if auth is None or not auth.user.is_active:
        return None
    return auth


def get_optional_user(auth: Optional[AuthContext] = Depends(get_optional_auth)) -> Optional[User]:
    return auth.user if auth else None


def get_current_auth(
    credentials: Optional[HTTPAuthorizationCredentials] = Depends(bearer_scheme),
    db: DBSession = Depends(get_db)
) -> AuthContext:
    if credentials is None:
        raise AppError("AUTH_REQUIRED", headers={"WWW-Authenticate": "Bearer"})

    auth = _resolve_auth(credentials, db)
    if auth is None:
        raise AppError("TOKEN_INVALID", headers={"WWW-Authenticate": "Bearer"})

    if not auth.user.is_active:
        raise AppError("ACCOUNT_INACTIVE")

    return auth


def get_current_user(auth: AuthContext = Depends(get_current_auth)) -> User:
    return auth.user


def get_current_admin(current_user: User = Depends(get_current_user)) -> User:
    # Penjaga semua endpoint /admin. Menyembunyikan menu di FE saja tidak cukup, karena
    # endpoint tetap bisa dipanggil langsung (misal lewat Postman) dengan token user biasa.
    if current_user.role != "admin":
        raise AppError("ADMIN_REQUIRED")
    return current_user


ADMIN_ERRORS = ("AUTH_REQUIRED", "TOKEN_INVALID", "ACCOUNT_INACTIVE", "ADMIN_REQUIRED")


def resolve_scope(
    db: DBSession,
    credentials: Optional[HTTPAuthorizationCredentials],
    session_id: Optional[str],
    required: bool
) -> Optional[Scope]:
    if credentials is not None:
        auth = get_current_auth(credentials, db)
        return Scope(user=auth.user, session=auth.session)

    if session_id:
        device_session = crud_session.get_active_session(db, session_id)
        if device_session is None:
            raise AppError("SESSION_INVALID")
        if device_session.user_id is not None:
            # Sesi milik akun terdaftar hanya boleh dipakai bersama token akun itu.
            raise AppError("SESSION_FORBIDDEN")
        return Scope(user=None, session=device_session)

    if required:
        raise AppError("AUTH_REQUIRED", message="Silakan login atau kirim session_id terlebih dahulu.")
    return None


def get_scope(
    session_id: Optional[str] = SESSION_ID_QUERY,
    credentials: Optional[HTTPAuthorizationCredentials] = Depends(bearer_scheme),
    db: DBSession = Depends(get_db)
) -> Scope:
    return resolve_scope(db, credentials, session_id, required=True)


SCOPE_ERRORS = ("AUTH_REQUIRED", "TOKEN_INVALID", "ACCOUNT_INACTIVE", "SESSION_INVALID", "SESSION_FORBIDDEN")
