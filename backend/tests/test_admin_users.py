import uuid

import pytest
from fastapi.testclient import TestClient

from app.core.limiter import limiter
from app.db.init_db import init_db
from app.db.make_admin import set_role
from app.main import app

init_db()

client = TestClient(app)
PASSWORD = "rahasia123"


@pytest.fixture(autouse=True)
def _reset_rate_limit():
    # Setiap test mendaftarkan akun baru; jangan sampai kena batas 5 register/menit.
    limiter.reset()


def _register() -> dict:
    name = f"u{uuid.uuid4().hex[:10]}"
    res = client.post("/api/v1/auth/register", json={
        "email": f"{name}@contoh.com", "username": name, "password": PASSWORD, "full_name": "Test User",
    })
    assert res.status_code == 201
    return res.json()["data"]


def _login(identifier: str) -> dict:
    res = client.post("/api/v1/auth/login", json={"identifier": identifier, "password": PASSWORD})
    assert res.status_code == 200
    return res.json()["data"]


def _headers(token: str) -> dict:
    return {"Authorization": f"Bearer {token}"}


def _admin_headers() -> tuple[dict, dict]:
    user = _register()["user"]
    set_role(user["username"], "admin")
    data = _login(user["username"])
    assert data["user"]["role"] == "admin"
    return _headers(data["access_token"]), data["user"]


def test_register_gives_user_role():
    assert _register()["user"]["role"] == "user"


def test_admin_endpoints_reject_guest_and_normal_user():
    assert client.get("/api/v1/admin/users").json()["error_code"] == "AUTH_REQUIRED"

    token = _register()["access_token"]
    res = client.get("/api/v1/admin/users", headers=_headers(token))
    assert res.status_code == 403
    assert res.json()["error_code"] == "ADMIN_REQUIRED"


def test_admin_crud_flow():
    headers, _ = _admin_headers()
    name = f"n{uuid.uuid4().hex[:10]}"

    res = client.post("/api/v1/admin/users", headers=headers, json={
        "email": f"{name}@contoh.com", "username": name, "password": PASSWORD, "role": "admin", "full_name": "Test User",
    })
    assert res.status_code == 201
    created = res.json()["data"]
    assert created["role"] == "user"  # field role dari request diabaikan
    assert "hashed_password" not in created

    res = client.post("/api/v1/admin/users", headers=headers, json={
        "email": f"{name}@contoh.com", "username": f"x{name}", "password": PASSWORD, "full_name": "Test User",
    })
    assert res.json()["error_code"] == "EMAIL_TAKEN"

    res = client.get("/api/v1/admin/users", headers=headers, params={"search": name})
    assert [u["id"] for u in res.json()["data"]["items"]] == [created["id"]]

    res = client.get(f"/api/v1/admin/users/{created['id']}", headers=headers)
    assert res.json()["data"]["username"] == name

    res = client.patch(f"/api/v1/admin/users/{created['id']}", headers=headers,
                       json={"full_name": "Budi Santoso"})
    assert res.json()["data"]["full_name"] == "Budi Santoso"

    user_token = _login(name)["access_token"]
    res = client.delete(f"/api/v1/admin/users/{created['id']}", headers=headers)
    assert res.json()["data"]["is_active"] is False

    # Token lama langsung ditolak dan login baru juga ditolak.
    assert client.get("/api/v1/auth/me", headers=_headers(user_token)).status_code in (401, 403)
    res = client.post("/api/v1/auth/login", json={"identifier": name, "password": PASSWORD})
    assert res.json()["error_code"] == "ACCOUNT_INACTIVE"

    res = client.patch(f"/api/v1/admin/users/{created['id']}", headers=headers, json={"is_active": True})
    assert res.json()["data"]["is_active"] is True
    _login(name)


def test_admin_cannot_change_admin_accounts():
    headers, me = _admin_headers()

    res = client.delete(f"/api/v1/admin/users/{me['id']}", headers=headers)
    assert res.json()["error_code"] == "ADMIN_ACCOUNT_LOCKED"

    res = client.patch(f"/api/v1/admin/users/{me['id']}", headers=headers, json={"full_name": "Example"})
    assert res.json()["error_code"] == "ADMIN_ACCOUNT_LOCKED"


def test_unknown_user_returns_404():
    headers, _ = _admin_headers()
    res = client.get("/api/v1/admin/users/999999999", headers=headers)
    assert res.json()["error_code"] == "USER_NOT_FOUND"
