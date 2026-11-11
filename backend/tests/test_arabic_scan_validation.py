import unittest
import io
from unittest.mock import AsyncMock, patch
from starlette.datastructures import UploadFile, Headers
from app.api.v1.endpoints.recognize import recognize_arabic_image
from app.core.errors import AppError
from app.utils.arabic_text import is_arabic_script_text


class ArabicScanValidationTest(unittest.TestCase):
    def test_arabic_letters_are_required(self):
        for text in ("", "Selamat datang", "123", "؟ َ", "كتاب hello"):
            with self.subTest(text=text):
                self.assertFalse(is_arabic_script_text(text))

    def test_arabic_with_harakat_numbers_and_punctuation(self):
        for text in ("كِتَابٌ", "السلام عليكم", "١٢٣ كتاب، نعم!"):
            with self.subTest(text=text):
                self.assertTrue(is_arabic_script_text(text))


class ArabicScanEndpointTest(unittest.IsolatedAsyncioTestCase):
    async def test_latin_ocr_is_rejected_before_translation(self):
        ocr = {"word_raw": "Selamat datang", "harakat": "Selamat datang"}
        image = UploadFile(file=io.BytesIO(b"test"), filename="test.jpg", headers=Headers({"content-type": "image/jpeg"}))
        with patch("app.api.v1.endpoints.recognize.resolve_scope", return_value=None), \
             patch("app.api.v1.endpoints.recognize.is_valid_image", return_value=True), \
             patch("app.api.v1.endpoints.recognize.preprocess_image_for_ocr", return_value=(b"test", {"content_type": "image/jpeg"})), \
             patch("app.api.v1.endpoints.recognize.ocr_service.extract_text", new=AsyncMock(return_value=ocr)), \
             patch("app.api.v1.endpoints.recognize.translate_arabic_to_indonesian_with_metadata", new=AsyncMock()) as translate:
            with self.assertRaises(AppError) as raised:
                await recognize_arabic_image.__wrapped__(request=None, image=image, session_id=None,
                                                        enable_translation=True, guest_mode=False, credentials=None, db=None)
            self.assertEqual(raised.exception.error_code, "NO_ARABIC_TEXT")
            translate.assert_not_awaited()
