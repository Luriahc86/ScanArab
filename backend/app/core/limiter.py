# Pembatas laju permintaan berbasis alamat IP klien yang mendukung reverse proxy (Nginx, VPS, Cloudflare).
# Dipakai endpoint autentikasi dan resource-intensive seperti /recognize dan /translate
# agar pencegahan spam, brute-force, dan kelebihan beban server berjalan efektif.

from fastapi import Request
from slowapi import Limiter
from slowapi.util import get_remote_address

from app.core.config import settings


def get_real_client_ip(request: Request) -> str:
    """
    Mengambil IP riil klien dengan memprioritaskan header reverse-proxy bila berada di balik VPS/Cloudflare,
    dan fallback ke alamat remote socket bawaan.
    """
    if settings.PUBLIC_SERVER_MODE:
        # Uvicorn's trusted proxy middleware resolves the client IP; never trust
        # arbitrary forwarded headers directly on the publicly exposed service.
        return get_remote_address(request) or "127.0.0.1"
    # 1. Cloudflare header
    cf_ip = request.headers.get("CF-Connecting-IP")
    if cf_ip:
        return cf_ip.strip()

    # 2. X-Forwarded-For header (ambil IP paling pertama / original client)
    forwarded = request.headers.get("X-Forwarded-For")
    if forwarded:
        parts = [p.strip() for p in forwarded.split(",") if p.strip()]
        if parts:
            return parts[0]

    # 3. X-Real-IP header
    real_ip = request.headers.get("X-Real-IP")
    if real_ip:
        return real_ip.strip()

    # 4. Fallback ke alamat soket bawaan slowapi
    return get_remote_address(request) or "127.0.0.1"


limiter = Limiter(
    key_func=get_real_client_ip,
    enabled=settings.RATE_LIMIT_ENABLED,
    default_limits=[]
)
