"""Exercise password changes against an isolated in-memory database."""
import unittest
from unittest.mock import patch

from fastapi.testclient import TestClient
from sqlalchemy import create_engine
from sqlalchemy.orm import sessionmaker
from sqlalchemy.pool import StaticPool

with patch("app.core.logging.setup_logging"):
    from app.main import app
from app.core.database import Base, get_db


class PasswordChangeFlowTest(unittest.TestCase):
    def test_change_password_and_new_session(self):
        engine = create_engine("sqlite://", connect_args={"check_same_thread": False}, poolclass=StaticPool)
        Base.metadata.create_all(engine)
        sessions = sessionmaker(bind=engine)

        def database():
            with sessions() as db:
                yield db

        app.dependency_overrides[get_db] = database
        try:
            with patch("app.main.init_db"), TestClient(app) as client:
                register = client.post("/api/v1/auth/register", json={
                    "email": "test@example.com", "username": "isolatedtest", "password": "Oldpass123", "full_name": "Test User"
                })
                self.assertEqual(register.status_code, 201, register.text)
                old_token = register.json()["data"]["access_token"]
                response = client.post("/api/v1/auth/change-password",
                    headers={"Authorization": f"Bearer {old_token}"},
                    json={"current_password": "Oldpass123", "new_password": "Newpass123"})
                self.assertEqual(response.status_code, 200, response.text)
                new_token = response.json()["data"]["access_token"]
                self.assertNotEqual(old_token, new_token)
                self.assertEqual(client.get("/api/v1/auth/me", headers={"Authorization": f"Bearer {new_token}"}).status_code, 200)
                self.assertEqual(client.get("/api/v1/auth/me", headers={"Authorization": f"Bearer {old_token}"}).status_code, 401)
        finally:
            app.dependency_overrides.clear()
            engine.dispose()
