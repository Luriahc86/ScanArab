"""Stateless guest scans must not read or mutate application database state."""
import io
import unittest
from unittest.mock import patch as mock_patch
from types import SimpleNamespace
from unittest.mock import AsyncMock, MagicMock, patch
from starlette.datastructures import Headers, UploadFile

from app.api.v1.endpoints.recognize import recognize_arabic_image
from app.core.errors import AppError
from app.services.translation_service import TranslationResult
from fastapi.testclient import TestClient
from app.core.database import get_db

with mock_patch("app.core.logging.setup_logging"):
    from app.main import app


class GuestScanTest(unittest.IsolatedAsyncioTestCase):
    async def call_scan(self, credentials=None, session_id=None):
        db = MagicMock()
        image = UploadFile(file=io.BytesIO(b"test"), filename="test.jpg", headers=Headers({"content-type": "image/jpeg"}))
        ocr = {"word_raw": "كتاب", "harakat": "كِتاب", "confidence": 0.9, "phonetic": "", "part_of_speech": ""}
        with patch("app.api.v1.endpoints.recognize.is_valid_image", return_value=True), \
             patch("app.api.v1.endpoints.recognize.preprocess_image_for_ocr", return_value=(b"test", {"content_type": "image/jpeg"})), \
             patch("app.api.v1.endpoints.recognize.ocr_service.extract_text", new=AsyncMock(return_value=ocr)), \
             patch("app.api.v1.endpoints.recognize.translate_arabic_to_indonesian_with_metadata", new=AsyncMock(return_value=TranslationResult("Buku"))):
            result = await recognize_arabic_image.__wrapped__(request=None, image=image, session_id=session_id,
                      enable_translation=True, guest_mode=True, credentials=credentials, db=db)
        db.assert_not_called()
        self.assertEqual(db.mock_calls, [])
        return result

    async def test_guest_has_no_cache_or_history_writes(self):
        result = await self.call_scan()
        self.assertIsNone(result["data"]["scan_id"])
        self.assertFalse(result["data"]["source_cached"])
        self.assertFalse(result["meta"]["saved"])
        self.assertEqual(result["data"]["translation"], "Buku")

    async def test_guest_rejects_credentials_and_sessions(self):
        for credentials, session_id in [(SimpleNamespace(credentials="token"), None), (None, "session")]:
            with self.assertRaises(AppError) as raised:
                await self.call_scan(credentials, session_id)
            self.assertEqual(raised.exception.error_code, "GUEST_AUTH_CONFLICT")


class GuestMultipartTest(unittest.TestCase):
    def test_http_guest_flag_never_touches_database(self):
        db = MagicMock()
        app.dependency_overrides[get_db] = lambda: db
        ocr = {"word_raw": "كتاب", "harakat": "كتاب", "confidence": 0.9, "phonetic": "", "part_of_speech": ""}
        try:
            with patch("app.api.v1.endpoints.recognize.is_valid_image", return_value=True), \
                 patch("app.api.v1.endpoints.recognize.preprocess_image_for_ocr", return_value=(b"test", {"content_type": "image/jpeg"})), \
                 patch("app.api.v1.endpoints.recognize.ocr_service.extract_text", new=AsyncMock(return_value=ocr)), \
                 patch("app.api.v1.endpoints.recognize.translate_arabic_to_indonesian_with_metadata", new=AsyncMock(return_value=TranslationResult("Buku"))):
                response = TestClient(app).post("/api/v1/recognize", data={"guest_mode": "true"},
                                                files={"image": ("test.jpg", b"test", "image/jpeg")})
            self.assertEqual(response.status_code, 200, response.text)
            self.assertTrue(response.json()["meta"]["guest_mode"])
            self.assertIsNone(response.json()["data"]["scan_id"])
            self.assertEqual(db.mock_calls, [])
        finally:
            app.dependency_overrides.pop(get_db, None)
