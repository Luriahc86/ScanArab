"""Explicit one-time provisioning; passwords are read from environment, never source."""
import os
from app.core.database import SessionLocal
from app.crud.crud_user import create_user, get_by_email
from app.db.init_db import init_db


def provision():
    entries = [
        ("ScanArabService11@gmail.com", "ScanArabService11", "ScanArab Admin", True, os.environ["SCANARAB_ADMIN_PASSWORD"]),
        ("ScanArabGuest11@gmail.com", "ScanArabGuest11", "ScanArab Guest", False, os.environ["SCANARAB_GUEST_PASSWORD"]),
    ]
    init_db()
    with SessionLocal() as db:
        for email, username, name, is_admin, password in entries:
            existing = get_by_email(db, email)
            if existing:
                if existing.is_admin != is_admin:
                    raise RuntimeError(f"Existing role differs for {email}; no account was changed.")
                continue
            user = create_user(db, email, username, password, name)
            user.is_admin = is_admin
        db.commit()


if __name__ == "__main__":
    provision()
