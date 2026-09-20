# Utilitas keamanan: hashing password dengan bcrypt, pembuatan dan pembacaan token akses
# JWT, serta pembuatan token reset password acak yang hanya disimpan dalam bentuk hash.

import calendar
import hashlib
import secrets
from datetime import datetime, timedelta
from typing import Optional

import bcrypt
import jwt

from app.core.config import settings

BCRYPT_MAX_BYTES = 72
TOKEN_TYPE_ACCESS = "access"
RESET_TOKEN_BYTES = 48
DUMMY_PASSWORD_HASH = "$2b$12$C6UzMDM.H6dfI/f/IKcEe.Ov9kkJmVLPKkzgF6XaqjXbzmhlgUyLe"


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


def to_epoch_utc(value: datetime) -> int:
    return calendar.timegm(value.utctimetuple())


def create_access_token(user_id: int) -> str:
    now = datetime.utcnow()
    payload = {
        "sub": str(user_id),
        "type": TOKEN_TYPE_ACCESS,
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

    if payload.get("sub") is None:
        return None

    return payload


def generate_reset_token() -> str:
    return secrets.token_urlsafe(RESET_TOKEN_BYTES)


def hash_reset_token(raw_token: str) -> str:
    return hashlib.sha256(raw_token.encode("utf-8")).hexdigest()
