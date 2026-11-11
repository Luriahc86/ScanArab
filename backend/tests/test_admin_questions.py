import io
import uuid

import pytest
from fastapi.testclient import TestClient
from PIL import Image

from app.api.v1.endpoints import admin_questions
from app.core.limiter import limiter
from app.db.init_db import init_db
from app.db.make_admin import set_role
from app.main import app

init_db()

client = TestClient(app)
PASSWORD = "rahasia123"
BASE = "/api/v1/admin/questions"


@pytest.fixture(autouse=True)
def _reset_rate_limit():
    limiter.reset()


def _register() -> dict:
    name = f"u{uuid.uuid4().hex[:10]}"
    res = client.post("/api/v1/auth/register", json={
        "email": f"{name}@contoh.com", "username": name, "password": PASSWORD,
    })
    assert res.status_code == 201
    return res.json()["data"]


def _headers(token: str) -> dict:
    return {"Authorization": f"Bearer {token}"}


@pytest.fixture
def admin() -> dict:
    user = _register()["user"]
    set_role(user["username"], "admin")
    res = client.post("/api/v1/auth/login", json={"identifier": user["username"], "password": PASSWORD})
    return _headers(res.json()["data"]["access_token"])


@pytest.fixture
def created(admin):
    """Catat id soal yang dibuat tes, lalu hapus semuanya supaya bank soal dev tetap bersih."""
    ids: list[int] = []
    yield ids
    for question_id in ids:
        client.delete(f"{BASE}/{question_id}", headers=admin)


def _create(admin, created, **body) -> dict:
    res = client.post(BASE, json=body, headers=admin)
    assert res.status_code == 201, res.json()
    data = res.json()["data"]
    created.append(data["id"])
    return data


def _jpeg() -> bytes:
    buf = io.BytesIO()
    Image.new("RGB", (1600, 900), (200, 30, 30)).save(buf, "JPEG")
    return buf.getvalue()


def test_bank_rejects_non_admin():
    assert client.get(BASE).json()["error_code"] == "AUTH_REQUIRED"
    token = _register()["access_token"]
    assert client.get(BASE, headers=_headers(token)).json()["error_code"] == "ADMIN_REQUIRED"


def test_create_validates_fields(admin):
    missing_meaning = client.post(BASE, json={"type": "multiple_choice", "arabic": "كتاب"}, headers=admin)
    assert missing_meaning.status_code == 422

    not_arabic = client.post(BASE, json={"type": "matching_image", "arabic": "kitab"}, headers=admin)
    assert not_arabic.status_code == 422


def test_crud_and_summary(admin, created):
    before = client.get(BASE, headers=admin).json()["data"]["summary"]

    q = _create(admin, created, type="multiple_choice", arabic="كِتَابٌ", meaning="Buku", transliteration="Kitābun")
    assert q["image_url"] is None

    summary = client.get(BASE, headers=admin).json()["data"]["summary"]
    assert summary["total_questions"] == before["total_questions"] + 1
    assert summary["multiple_choice"] == before["multiple_choice"] + 1
    assert (summary["minimum_questions"], summary["maximum_questions"]) == (40, 200)

    res = client.patch(f"{BASE}/{q['id']}", json={"meaning": "Kitab", "transliteration": ""}, headers=admin)
    assert res.json()["data"]["meaning"] == "Kitab"
    assert res.json()["data"]["transliteration"] is None

    assert client.delete(f"{BASE}/{q['id']}", headers=admin).status_code == 200
    created.remove(q["id"])
    assert client.get(f"{BASE}/{q['id']}", headers=admin).json()["error_code"] == "QUESTION_NOT_FOUND"


def test_bank_full_rejected(admin, created, monkeypatch):
    total = client.get(BASE, headers=admin).json()["data"]["summary"]["total_questions"]
    monkeypatch.setattr(admin_questions, "MAX_QUESTIONS", total + 1)

    _create(admin, created, type="matching_image", arabic="قَلَمٌ")
    res = client.post(BASE, json={"type": "matching_image", "arabic": "بَابٌ"}, headers=admin)
    assert res.status_code == 409
    assert res.json()["error_code"] == "QUESTION_BANK_FULL"


def test_image_upload_replace_and_rules(admin, created):
    mc = _create(admin, created, type="multiple_choice", arabic="بَيْتٌ", meaning="Rumah")
    res = client.put(f"{BASE}/{mc['id']}/image", files={"image": ("a.jpg", _jpeg(), "image/jpeg")}, headers=admin)
    assert res.json()["error_code"] == "QUESTION_IMAGE_NOT_ALLOWED"

    m = _create(admin, created, type="matching_image", arabic="بَيْتٌ")
    bad = client.put(f"{BASE}/{m['id']}/image", files={"image": ("a.jpg", b"bukan gambar", "image/jpeg")}, headers=admin)
    assert bad.json()["error_code"] == "INVALID_IMAGE"

    first = client.put(f"{BASE}/{m['id']}/image", files={"image": ("a.jpg", _jpeg(), "image/jpeg")}, headers=admin)
    first_url = first.json()["data"]["image_url"]
    served = client.get(first_url)
    assert served.status_code == 200
    assert Image.open(io.BytesIO(served.content)).size == (1024, 576)

    # Edit teks tidak menghapus gambar; unggah ulang mengganti dan menghapus file lama.
    edited = client.patch(f"{BASE}/{m['id']}", json={"arabic": "بَيْتٌ كَبِيرٌ"}, headers=admin)
    assert edited.json()["data"]["image_url"] == first_url
    second = client.put(f"{BASE}/{m['id']}/image", files={"image": ("b.jpg", _jpeg(), "image/jpeg")}, headers=admin)
    assert second.json()["data"]["image_url"] != first_url
    assert client.get(first_url).status_code == 404


def test_multiple_choice_quiz_uses_bank(admin, created):
    words = [("كِتَابٌ", "Buku uji"), ("قَلَمٌ", "Pena uji"), ("بَابٌ", "Pintu uji"), ("بَيْتٌ", "Rumah uji")]
    for arabic, meaning in words:
        _create(admin, created, type="multiple_choice", arabic=arabic, meaning=meaning)

    user = _headers(_register()["access_token"])
    quiz = client.get("/api/v1/quiz/vocab?limit=5&question_type=arabic_to_indonesian", headers=user)
    assert quiz.status_code == 200
    question = quiz.json()["data"]["questions"][0]
    bank = client.get(f"{BASE}/{question['word_id']}", headers=admin).json()["data"]
    assert (question["prompt"], question["correct_answer"]) == (bank["arabic"], bank["meaning"])
    assert len(question["options"]) == 4

    submit = client.post("/api/v1/quiz/submit", headers=user, json={"answers": [{
        "word_id": question["word_id"], "question_type": "arabic_to_indonesian",
        "selected_answer": question["correct_answer"],
    }]})
    assert submit.json()["data"]["score"] == 100


def test_matching_quiz_flow(admin, created):
    ids = []
    for arabic in ["كِتَابٌ", "قَلَمٌ", "بَابٌ", "بَيْتٌ"]:
        q = _create(admin, created, type="matching_image", arabic=arabic)
        client.put(f"{BASE}/{q['id']}/image", files={"image": ("a.jpg", _jpeg(), "image/jpeg")}, headers=admin)
        ids.append(q["id"])

    user = _headers(_register()["access_token"])
    quiz = client.get("/api/v1/quiz/matching?limit=4", headers=user).json()["data"]
    assert len(quiz["pairs"]) == 4 == len(quiz["images"])
    assert {p["question_id"] for p in quiz["pairs"]} == {i["image_id"] for i in quiz["images"]}

    first, second = quiz["pairs"][0]["question_id"], quiz["pairs"][1]["question_id"]
    submit = client.post("/api/v1/quiz/matching/submit", headers=user, json={"answers": [
        {"question_id": first, "selected_image_id": first},
        {"question_id": second, "selected_image_id": first},
    ]})
    data = submit.json()["data"]
    assert (data["total"], data["correct"], data["score"]) == (2, 1, 50)

    unknown = client.post("/api/v1/quiz/matching/submit", headers=user, json={"answers": [
        {"question_id": 999_999_999, "selected_image_id": 1},
    ]})
    assert unknown.json()["error_code"] == "QUESTION_NOT_FOUND"
