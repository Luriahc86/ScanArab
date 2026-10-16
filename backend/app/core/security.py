# Utilitas keamanan: hashing password dengan bcrypt, pembuatan dan pembacaan token akses
# JWT, serta pembuatan token reset password acak yang hanya disimpan dalam bentuk hash.

import hashlib
import secrets
from datetime import datetime, timedelta
from typing import Optional

import bcrypt
import jwt

from app.core.config import settings
from app.utils.clock import utc_now

BCRYPT_MAX_BYTES = 72
TOKEN_TYPE_ACCESS = "access"
RESET_TOKEN_BYTES = 48
DUMMY_PASSWORD_HASH = bcrypt.hashpw(secrets.token_bytes(32), bcrypt.gensalt()).decode("utf-8")


def hash_password(plain_password: str) -> str:
    password_bytes = plain_password.encode("utf-8")[:BCRYPT_MAX_BYTES]
    return bcrypt.hashpw(password_bytes, bcrypt.gensalt()).decode("utf-8")


def verify_password(plain_password: str, hashed_password: str) -> bool:
    try:
        return bcrypt.checkpw(
            plain_password.encode("utf-8")[:BCRYPT_MAX_BYTES],
            hashed_password.encode("utf-8")
        )
    except (ValueError, TypeError):
        return False


def waste_password_cycle(plain_password: str) -> None:
    verify_password(plain_password, DUMMY_PASSWORD_HASH)


def password_stamp(password_changed_at: Optional[datetime]) -> Optional[str]:
    return password_changed_at.isoformat() if password_changed_at else None


def create_access_token(
    user_id: int,
    session_id: str,
    password_changed_at: Optional[datetime] = None
) -> str:
    # "sid" mengikat token ke satu sesi perangkat, sehingga logout (mengakhiri sesi)
    # langsung mematikan token itu tanpa perlu menunggu kedaluwarsa.
    now = utc_now()
    payload = {
        "sub": str(user_id),
        "sid": session_id,
        "type": TOKEN_TYPE_ACCESS,
        "pct": password_stamp(password_changed_at),
        "iat": now,
        "exp": now + timedelta(minutes=settings.ACCESS_TOKEN_EXPIRE_MINUTES)
    }
    return jwt.encode(payload, settings.SECRET_KEY, algorithm=settings.ALGORITHM)


def decode_access_token(token: str) -> Optional[dict]:
    try:
        payload = jwt.decode(token, settings.SECRET_KEY, algorithms=[settings.ALGORITHM])
    except jwt.PyJWTError:
        return None

    if payload.get("type") != TOKEN_TYPE_ACCESS:
        return None

    if payload.get("sub") is None or payload.get("sid") is None:
        return None

    return payload


def generate_reset_token() -> str:
    return secrets.token_urlsafe(RESET_TOKEN_BYTES)


def hash_reset_token(raw_token: str) -> str:
    return hashlib.sha256(raw_token.encode("utf-8")).hexdigest()
