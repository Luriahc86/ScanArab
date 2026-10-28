import pytest
from starlette.requests import Request

from app.core.errors import ERROR_CATALOG, AppError
from app.core.limiter import get_real_client_ip


def test_error_catalog_structure():
    assert "INVALID_IMAGE" in ERROR_CATALOG
    assert "IMAGE_TOO_LARGE" in ERROR_CATALOG
    assert "NO_ARABIC_TEXT" in ERROR_CATALOG
    assert "RATE_LIMITED" in ERROR_CATALOG
    assert "OCR_UNAVAILABLE" in ERROR_CATALOG
    assert "OCR_TIMEOUT" in ERROR_CATALOG

    for code, (status_code, default_msg) in ERROR_CATALOG.items():
        assert isinstance(status_code, int)
        assert 400 <= status_code < 600
        assert isinstance(default_msg, str) and len(default_msg) > 0


def test_app_error_instantiation():
    err = AppError("INVALID_IMAGE")
    assert err.status_code == 400
    assert err.error_code == "INVALID_IMAGE"
    assert "gambar" in err.message.lower()

    custom_err = AppError("IMAGE_TOO_LARGE", message="Custom max size")
    assert custom_err.status_code == 413
    assert custom_err.message == "Custom max size"


def test_limiter_proxy_ip_resolution():
    # 1. CF-Connecting-IP (Cloudflare)
    scope_cf = {
        "type": "http",
        "headers": [(b"cf-connecting-ip", b"203.0.113.195")],
        "client": ("127.0.0.1", 12345),
    }
    req_cf = Request(scope_cf)
    assert get_real_client_ip(req_cf) == "203.0.113.195"

    # 2. X-Forwarded-For (Nginx reverse proxy, multi-hop)
    scope_xff = {
        "type": "http",
        "headers": [(b"x-forwarded-for", b"198.51.100.42, 10.0.0.1")],
        "client": ("127.0.0.1", 12345),
    }
    req_xff = Request(scope_xff)
    assert get_real_client_ip(req_xff) == "198.51.100.42"

    # 3. X-Real-IP
    scope_xreal = {
        "type": "http",
        "headers": [(b"x-real-ip", b"198.51.100.99")],
        "client": ("127.0.0.1", 12345),
    }
    req_xreal = Request(scope_xreal)
    assert get_real_client_ip(req_xreal) == "198.51.100.99"

    # 4. Fallback ke remote host langsung
    scope_direct = {
        "type": "http",
        "headers": [],
        "client": ("192.168.1.50", 12345),
    }
    req_direct = Request(scope_direct)
    assert get_real_client_ip(req_direct) == "192.168.1.50"
