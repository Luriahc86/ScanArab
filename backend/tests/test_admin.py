import io
import pytest
from fastapi.testclient import TestClient
from PIL import Image
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from sqlalchemy.pool import StaticPool

from app.main import app
from app.core.database import Base, get_db
from app.crud.crud_user import create_user
from app.db.seed_questions import seed_questions
from app.models.question import Question


@pytest.fixture
def admin_api():
    engine = create_engine("sqlite://", connect_args={"check_same_thread": False}, poolclass=StaticPool)
    Base.metadata.create_all(engine)
    factory = sessionmaker(bind=engine)
    with factory() as db:
        admin = create_user(db, "admin@example.com", "admin", "AdminPass123")
        admin.is_admin = True
        create_user(db, "user@example.com", "student", "StudentPass123")
        seed_questions(db)
    def override_db():
        with factory() as db:
            yield db
    app.dependency_overrides[get_db] = override_db
    client = TestClient(app)
    def login(email, password):
        response = client.post("/api/v1/auth/login", json={"identifier": email, "password": password})
        assert response.status_code == 200, response.text
        return {"Authorization": "Bearer " + response.json()["data"]["access_token"]}
    admin_header = login("admin@example.com", "AdminPass123")
    user_header = login("user@example.com", "StudentPass123")
    yield client, admin_header, user_header, login, factory
    app.dependency_overrides.clear()
    engine.dispose()


def test_admin_authorization_and_protected_account(admin_api):
    client, admin, user, _, _ = admin_api
    for path in ("questions", "accounts"):
        assert client.get(f"/api/v1/admin/{path}").status_code == 401
        assert client.get(f"/api/v1/admin/{path}", headers=user).status_code == 403
    assert client.post("/api/v1/admin/questions", headers=user, json={"harakat_text": "test", "meaning": "test"}).status_code == 403
    admin_id = client.get("/api/v1/auth/me", headers=admin).json()["data"]["id"]
    assert client.delete(f"/api/v1/admin/accounts/{admin_id}", headers=admin).status_code == 403
    assert client.put(f"/api/v1/admin/accounts/{admin_id}", headers=admin,
        json={"email": "admin@example.com", "username": "admin"}).status_code == 405
    assert len(client.get("/api/v1/admin/accounts", headers=admin).json()["data"]) == 1


def test_question_crud_upload_and_user_quiz(admin_api):
    client, admin, user, _, _ = admin_api
    assert len(client.get("/api/v1/admin/questions", headers=admin).json()["data"]) == 50
    payload = {"harakat_text": "قَلَمٌ جَدِيدٌ", "meaning": "Pena baru", "phonetic": "Qalamun jadidun", "quiz_type": "matching_image"}
    response = client.post("/api/v1/admin/questions", headers=admin, json=payload)
    assert response.status_code == 200
    assert client.get("/api/v1/quiz/matching", headers=user).json()["data"] == []
    qid = response.json()["data"]["word_id"]
    path = f"/api/v1/admin/questions/{qid}"
    assert client.get(path, headers=admin).json()["data"]["meaning"] == ""
    payload["meaning"] = "Pena yang baru"
    assert client.put(path, headers=admin, json=payload).status_code == 200
    assert client.post(path + "/image", headers=admin, files={"image": ("bad.jpg", b"invalid", "image/jpeg")}).status_code == 400
    assert client.post(path + "/image", headers=admin, files={"image": ("big.jpg", b"x" * (5 * 1024 * 1024 + 1), "image/jpeg")}).status_code == 413
    image = io.BytesIO()
    Image.new("RGB", (64, 64), "red").save(image, "PNG")
    result = client.post(path + "/image", headers=admin, files={"image": ("sample.png", image.getvalue(), "image/png")})
    assert result.status_code == 200
    image_path = "/api/v1/" + result.json()["data"]["image_url"]
    assert client.get(image_path).headers["content-type"] == "image/jpeg"
    matching = client.get("/api/v1/quiz/matching", headers=user).json()["data"]
    assert matching[0]["word_id"] == qid
    answers = {"answers": [{"word_id": qid, "question_type": "matching_image", "selected_answer": str(qid)}]}
    assert client.post("/api/v1/quiz/submit", headers=user, json=answers).json()["data"]["score"] == 100
    assert client.delete(path + "/image", headers=admin).status_code == 200
    assert client.get(image_path).status_code == 404
    assert client.delete(path, headers=admin).status_code == 200
    assert client.post("/api/v1/quiz/submit", headers=user, json=answers).status_code == 404


def test_accounts_are_read_delete_only(admin_api):
    client, admin, user, _, _ = admin_api
    user_id = client.get("/api/v1/auth/me", headers=user).json()["data"]["id"]
    path = f"/api/v1/admin/accounts/{user_id}"
    payload = {"email": "created@example.com", "username": "created", "password": "Original123"}
    assert client.post("/api/v1/admin/accounts", headers=admin, json=payload).status_code == 405
    assert client.put(path, headers=admin, json=payload).status_code == 405
    assert client.get(path, headers=admin).json()["data"]["email"] == "user@example.com"
    assert client.delete(path, headers=user).status_code == 403
    assert client.delete(path, headers=admin).status_code == 200
    assert client.get(path, headers=admin).status_code == 404
    assert client.get("/api/v1/auth/me", headers=user).status_code == 401


def test_bank_capacity_and_validation(admin_api):
    client, admin, _, _, factory = admin_api
    with factory() as db:
        db.add_all([Question(harakat_text=f"test {i}", meaning=f"meaning {i}") for i in range(20)])
        db.commit()
    assert client.post("/api/v1/admin/questions", headers=admin, json={"harakat_text": "test", "meaning": "test"}).status_code == 400
    assert client.post("/api/v1/admin/questions", headers=admin, json={"harakat_text": "  ", "meaning": "test"}).status_code == 422
    assert client.post("/api/v1/admin/accounts", headers=admin,
        json={"email": "test@example.com", "username": "test", "password": "Password123", "is_admin": True}).status_code == 405


def test_quiz_types_are_separate_and_editable(admin_api):
    client, admin, user, _, factory = admin_api
    with factory() as db:
        db.query(Question).delete()
        db.add_all([Question(harakat_text=f"arabic {i}", meaning=f"meaning {i}") for i in range(4)])
        matching = Question(harakat_text="matching", meaning="image meaning", quiz_type="matching_image", image=b"image")
        db.add(matching)
        db.commit()
        matching_id = matching.word_id
    mc = client.get("/api/v1/quiz/vocab?limit=20", headers=user).json()["data"]["questions"]
    assert len(mc) == 4
    assert all(q["word_id"] != matching_id for q in mc)
    assert len(client.get("/api/v1/quiz/matching", headers=user).json()["data"]) == 1
    path = f"/api/v1/admin/questions/{matching_id}"
    response = client.put(path, headers=admin, json={"harakat_text": "moved", "meaning": "moved answer", "quiz_type": "multiple_choice"})
    assert response.status_code == 200
    assert client.get("/api/v1/quiz/matching", headers=user).json()["data"] == []
    mc = client.get("/api/v1/quiz/vocab?limit=20", headers=user).json()["data"]["questions"]
    assert len(mc) == 5
    assert client.put(path, headers=admin, json={"harakat_text": "moved", "meaning": "moved answer", "quiz_type": "unknown"}).status_code == 422


def test_matching_requires_only_arabic_and_scores_image_identity(admin_api):
    client, admin, user, _, _ = admin_api
    payload = {"harakat_text": "matching word", "quiz_type": "matching_image"}
    first = client.post("/api/v1/admin/questions", headers=admin, json=payload)
    second = client.post("/api/v1/admin/questions", headers=admin, json=payload)
    assert first.status_code == second.status_code == 200
    a, b = first.json()["data"]["word_id"], second.json()["data"]["word_id"]
    assert first.json()["data"]["meaning"] == ""
    assert first.json()["data"]["phonetic"] is None
    answers = {"answers": [{"word_id": a, "question_type": "matching_image", "selected_answer": str(b)}]}
    assert client.post("/api/v1/quiz/submit", headers=user, json=answers).json()["data"]["score"] == 0
    answers["answers"][0]["selected_answer"] = str(a)
    assert client.post("/api/v1/quiz/submit", headers=user, json=answers).json()["data"]["score"] == 100
    answers["answers"][0]["question_type"] = "arabic_to_indonesian"
    assert client.post("/api/v1/quiz/submit", headers=user, json=answers).status_code == 400
    payload["quiz_type"] = "multiple_choice"
    assert client.post("/api/v1/admin/questions", headers=admin, json=payload).status_code == 422
