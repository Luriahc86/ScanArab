"""Matching scoring with an isolated in-memory database; no development data is changed."""
import unittest
from types import SimpleNamespace
from unittest.mock import patch
from uuid import uuid4

from fastapi.testclient import TestClient
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from sqlalchemy.pool import StaticPool

with patch("app.core.logging.setup_logging"):
    from app.main import app
from app.api.deps import Scope, get_scope
from app.core.database import Base, get_db
from app.models.quiz_attempt import QuizAttempt
from app.models.quiz_question import QuizQuestion


class MatchingScoringTest(unittest.TestCase):
    def setUp(self):
        self.engine = create_engine("sqlite://", connect_args={"check_same_thread": False}, poolclass=StaticPool)
        Base.metadata.create_all(self.engine)
        self.session = sessionmaker(bind=self.engine)
        with self.session() as db:
            db.add_all(QuizQuestion(id=i, type="matching_image", arabic=f"كتاب {i}", image_path=f"questions/{i}.png") for i in range(1, 5))
            db.add(QuizQuestion(id=5, type="multiple_choice", arabic="بيت", meaning="Rumah"))
            db.commit()

        def database():
            with self.session() as db:
                yield db

        app.dependency_overrides[get_db] = database
        session_id = uuid4()
        app.dependency_overrides[get_scope] = lambda: Scope(user=None, session=SimpleNamespace(session_id=session_id))
        self.client = TestClient(app)

    def tearDown(self):
        self.client.close()
        app.dependency_overrides.pop(get_db, None)
        app.dependency_overrides.pop(get_scope, None)
        self.engine.dispose()

    def submit(self, wrong_count):
        attempts = [{"question_id": 1, "selected_image_id": 2}] * wrong_count
        attempts += [{"question_id": i, "selected_image_id": i} for i in range(1, 5)]
        response = self.client.post("/api/v1/quiz/matching/submit", json={"answers": attempts})
        self.assertEqual(response.status_code, 200, response.text)
        with self.session() as db:
            self.assertEqual(db.query(QuizAttempt).count(), len(attempts))
        return response.json()["data"]

    def test_four_correct_on_first_try(self):
        result = self.submit(0)
        self.assertEqual((result["correct"], result["total"], result["score"]), (4, 4, 100))

    def test_wrong_then_retry_counts_every_attempt(self):
        result = self.submit(1)
        self.assertEqual((result["correct"], result["total"], result["score"]), (4, 5, 80))
        self.assertFalse(result["results"][0]["is_correct"])
        self.assertTrue(result["results"][1]["is_correct"])

    def test_more_than_ten_attempts_are_accepted(self):
        result = self.submit(8)
        self.assertEqual((result["correct"], result["total"], result["score"]), (4, 12, 33))

    def test_retries_replay_original_result_without_duplicate_attempts(self):
        for path, body in [
            ("/api/v1/quiz/matching/submit", {"answers": [{"question_id": 1, "selected_image_id": 2}, {"question_id": 1, "selected_image_id": 1}]}),
            ("/api/v1/quiz/submit", {"answers": [{"word_id": 5, "question_type": "arabic_to_indonesian", "selected_answer": "Rumah"}]}),
        ]:
            headers = {"Idempotency-Key": "test-round"}
            first = self.client.post(path, json=body, headers=headers)
            self.assertEqual(first.status_code, 200, first.text)
            second = self.client.post(path, json=body, headers=headers)
            self.assertEqual(second.status_code, 200, second.text)
            self.assertEqual(first.json()["data"], second.json()["data"])
            changed = {"answers": body["answers"] * 2}
            conflict = self.client.post(path, json=changed, headers=headers)
            self.assertEqual(conflict.status_code, 409, conflict.text)
            self.assertEqual(conflict.json()["error_code"], "IDEMPOTENCY_CONFLICT")
        with self.session() as db:
            self.assertEqual(db.query(QuizAttempt).count(), 3)

    def test_invalid_question_does_not_persist_key(self):
        headers = {"Idempotency-Key": "bad-then-valid"}
        missing = {"answers": [{"question_id": 99999, "selected_image_id": 99999}]}
        response = self.client.post("/api/v1/quiz/matching/submit", json=missing, headers=headers)
        self.assertEqual(response.status_code, 404, response.text)
        valid = {"answers": [{"question_id": 1, "selected_image_id": 1}]}
        response = self.client.post("/api/v1/quiz/matching/submit", json=valid, headers=headers)
        self.assertEqual(response.status_code, 200, response.text)

    def test_summary_separates_matching_from_multiple_choice(self):
        self.submit(1)
        response = self.client.post("/api/v1/quiz/submit", json={"answers": [
            {"word_id": 5, "question_type": "arabic_to_indonesian", "selected_answer": "Rumah"}
        ]})
        self.assertEqual(response.status_code, 200, response.text)
        response = self.client.get("/api/v1/quiz/summary")
        self.assertEqual(response.status_code, 200, response.text)
        data = response.json()["data"]
        self.assertEqual((data["multiple_choice_recent"]["correct"], data["multiple_choice_recent"]["answered"]), (1, 1))
        self.assertEqual(data["matching_latest"], {"correct": 4, "total": 5, "score": 80})
        self.assertEqual(data["recent"]["answered"], 6)

    def test_guest_question_endpoints_do_not_create_sessions_or_attempts(self):
        from app.models.session import Session as DeviceSession
        from app.models.quiz_submission import QuizSubmission
        with self.session() as db:
            db.add_all(QuizQuestion(id=i, type="multiple_choice", arabic=f"kata{i}", meaning=f"meaning{i}") for i in range(6, 9))
            db.commit()
        app.dependency_overrides.pop(get_scope, None)
        for path in ("/api/v1/guest/quiz/vocab", "/api/v1/guest/quiz/matching"):
            response = self.client.get(path)
            self.assertEqual(response.status_code, 200, response.text)
        with self.session() as db:
            self.assertEqual(db.query(QuizAttempt).count(), 0)
            self.assertEqual(db.query(QuizSubmission).count(), 0)
            self.assertEqual(db.query(DeviceSession).count(), 0)


if __name__ == "__main__":
    unittest.main()
