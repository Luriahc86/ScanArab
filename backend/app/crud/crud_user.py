# Operasi database untuk tabel users: pencarian akun, pembuatan akun baru,
# pembaruan password beserta penanda waktunya, pembaruan data profil, serta daftar akun
# berhalaman untuk dashboard admin.

from typing import Optional

from sqlalchemy import func, or_
from sqlalchemy.orm import Session as DBSession

from app.core.security import hash_password
from app.models.user import User
from app.utils.clock import utc_now


def get_by_id(db: DBSession, user_id: int) -> Optional[User]:
    return db.query(User).filter(User.id == user_id).one_or_none()


def get_by_email(db: DBSession, email: str) -> Optional[User]:
    return db.query(User).filter(User.email == email.lower()).one_or_none()


def get_by_username(db: DBSession, username: str) -> Optional[User]:
    # Tidak peka huruf besar/kecil agar "Budi" dan "budi" tidak bisa jadi dua akun.
    # first() dipakai karena database lama mungkin sudah berisi username yang hanya beda huruf.
    return db.query(User).filter(func.lower(User.username) == username.lower()).first()


def get_by_identifier(db: DBSession, identifier: str) -> Optional[User]:
    user = get_by_email(db, identifier)
    if user is not None:
        return user
    return get_by_username(db, identifier)


def create_user(
    db: DBSession,
    email: str,
    username: str,
    password: str,
    full_name: Optional[str] = None
) -> User:
    user = User(
        email=email.lower(),
        username=username,
        hashed_password=hash_password(password),
        full_name=full_name,
        password_changed_at=utc_now()
    )
    db.add(user)
    db.flush()
    return user


def update_password(db: DBSession, user: User, new_password: str) -> User:
    user.hashed_password = hash_password(new_password)
    user.password_changed_at = utc_now()
    db.flush()
    return user


def update_profile(
    db: DBSession,
    user: User,
    full_name: Optional[str] = None,
    username: Optional[str] = None
) -> User:
    if full_name is not None:
        user.full_name = full_name
    if username is not None:
        user.username = username
    db.flush()
    return user


def list_users(
    db: DBSession,
    search: Optional[str],
    is_active: Optional[bool],
    page: int,
    limit: int
) -> tuple[list[User], int]:
    query = db.query(User)

    if search:
        pattern = f"%{search}%"
        query = query.filter(or_(
            User.email.ilike(pattern),
            User.username.ilike(pattern),
            User.full_name.ilike(pattern),
        ))

    if is_active is not None:
        query = query.filter(User.is_active.is_(is_active))

    total = query.count()
    items = (
        query.order_by(User.created_at.desc(), User.id.desc())
        .offset((page - 1) * limit)
        .limit(limit)
        .all()
    )
    return items, total
