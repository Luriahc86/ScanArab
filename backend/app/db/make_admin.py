# Script untuk menjadikan akun yang sudah terdaftar sebagai admin, atau mengembalikannya
# jadi user biasa. Ini satu-satunya cara mengubah role, karena API sengaja tidak
# menyediakannya. Akunnya daftar dulu lewat aplikasi (POST /auth/register), lalu:
#
#   python -m app.db.make_admin <email atau username>
#   python -m app.db.make_admin <email atau username> --revoke

import sys

from app.core.database import SessionLocal
from app.crud import crud_user
from app.db.init_db import init_db


def set_role(identifier: str, role: str) -> bool:
    db = SessionLocal()
    try:
        user = crud_user.get_by_identifier(db, identifier)
        if user is None:
            return False
        user.role = role
        db.commit()
        return True
    finally:
        db.close()


if __name__ == "__main__":
    args = [arg for arg in sys.argv[1:] if arg != "--revoke"]
    if len(args) != 1:
        sys.exit("Pemakaian: python -m app.db.make_admin <email atau username> [--revoke]")

    role = "user" if "--revoke" in sys.argv else "admin"
    init_db()
    if not set_role(args[0], role):
        sys.exit(f"Akun '{args[0]}' tidak ditemukan.")
    print(f"Role akun '{args[0]}' sekarang: {role}")
