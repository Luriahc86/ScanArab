# Pembatas laju permintaan berbasis alamat IP, dipakai endpoint autentikasi agar
# percobaan tebak password dan penyalahgunaan lupa password tidak bisa diulang tanpa batas.

from slowapi import Limiter
from slowapi.util import get_remote_address

from app.core.config import settings

limiter = Limiter(
    key_func=get_remote_address,
    enabled=settings.RATE_LIMIT_ENABLED
)
