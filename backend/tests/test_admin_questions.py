import uuid

from fastapi.testclient import TestClient

from app.core.limiter import limiter
from app.db.init_db import init_db
from app.db.make_admin import set_role
from app.main import app


init_db()
client = TestClient(app)
PASSWORD = "rahasia123"


def _register(username: str) -> dict:
    response = client.post("/api/v1/auth/register", json={
        "email": f"{username}@contoh.com",
        "username": username,
        "password": PASSWORD,
    })
    assert response.status_code == 201
    return response.json()["data"]


def _headers(token: str) -> dict:
    return {"Authorization": f"Bearer {token}"}


def _admin_headers() -> dict:
    username = f"admin{uuid.uuid4().hex[:10]}"
    user = _register(username)["user"]
    set_role(user["username"], "admin")
    response = client.post("/api/v1/auth/login", json={
        "identifier": username,
        "password": PASSWORD,
    })
    assert response.status_code == 200
    return _headers(response.json()["data"]["access_token"])


def setup_function():
    limiter.reset()


def test_admin_question_crud_flow():
    headers = _admin_headers()
    payload = {
        "question_type": "multiple_choice",
        "arabic_text": "كِتَابٌ",
        "indonesian_text": "Buku",
        "transliteration": "Kitābun",
        "options": ["Buku", "Pena", "Rumah", "Pintu"],
        "correct_answer": "Buku",
    }

    response = client.post("/api/v1/admin/questions", headers=headers, json=payload)
    assert response.status_code == 201
    created = response.json()["data"]
    question_id = created["id"]
    assert created["question_type"] == "multiple_choice"

    response = client.get("/api/v1/admin/questions", headers=headers, params={
        "search": "Kitābun",
    })
    assert response.status_code == 200
    assert response.json()["data"]["pagination"]["total_items"] >= 1
    assert any(item["id"] == question_id for item in response.json()["data"]["items"])

    response = client.get(f"/api/v1/admin/questions/{question_id}", headers=headers)
    assert response.status_code == 200
    assert response.json()["data"]["arabic_text"] == "كِتَابٌ"

    response = client.patch(
        f"/api/v1/admin/questions/{question_id}",
        headers=headers,
        json={"indonesian_text": "Sebuah buku"},
    )
    assert response.status_code == 200
    assert response.json()["data"]["indonesian_text"] == "Sebuah buku"

    response = client.delete(f"/api/v1/admin/questions/{question_id}", headers=headers)
    assert response.status_code == 200
    assert response.json()["data"] is None

    response = client.get(f"/api/v1/admin/questions/{question_id}", headers=headers)
    assert response.status_code == 404
    assert response.json()["error_code"] == "QUESTION_NOT_FOUND"


def test_question_validation_and_admin_guard():
    user = _register(f"user{uuid.uuid4().hex[:10]}")
    response = client.get("/api/v1/admin/questions", headers=_headers(user["access_token"]))
    assert response.status_code == 403
    assert response.json()["error_code"] == "ADMIN_REQUIRED"

    headers = _admin_headers()
    response = client.post("/api/v1/admin/questions", headers=headers, json={
        "question_type": "multiple_choice",
        "arabic_text": "قَلَمٌ",
        "indonesian_text": "Pena",
        "options": ["Pena", "Buku", "Rumah", "Pintu"],
        "correct_answer": "Tidak ada",
    })
    assert response.status_code == 422
    assert response.json()["error_code"] == "VALIDATION_ERROR"
