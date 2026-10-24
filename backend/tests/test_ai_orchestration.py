"""Mocked contract tests for the backend's QARI-OCR -> NLLB orchestration."""

import io
from types import SimpleNamespace

from fastapi.testclient import TestClient
from PIL import Image
import pytest

from app.api.v1.endpoints import recognize as recognize_endpoint
from app.core.errors import AppError
from app.main import app
from app.services.translation_service import TranslationResult
from app.services.ocr_service import OcrService


client = TestClient(app)


def _image_bytes() -> bytes:
    image = Image.new("RGB", (32, 32), color="white")
    buffer = io.BytesIO()
    image.save(buffer, format="JPEG")
    return buffer.getvalue()


def _patch_no_cache(monkeypatch) -> None:
    monkeypatch.setattr(recognize_endpoint.crud_vocabulary, "get_by_word", lambda *_args: None)
    monkeypatch.setattr(
        recognize_endpoint.crud_vocabulary,
        "create_word",
        lambda *_args, **_kwargs: SimpleNamespace(word_id=1),
    )


async def _qari_success(*_args, **_kwargs):
    return {
        "word_raw": "كتاب اختبار",
        "harakat": "كِتَابُ اخْتِبَارٍ",
        "harakat_status": "vocalized",
        "confidence": 0.91,
        "phonetic": "",
        "part_of_speech": "",
        "http_latency_sec": 1.2,
        "inference_latency_sec": 1.1,
    }


async def _translation_success(text: str) -> TranslationResult:
    assert text == "كتاب اختبار"
    return TranslationResult("Buku uji.", http_latency_sec=0.31, inference_latency_sec=0.29)


def _post_image():
    return client.post(
        "/api/v1/recognize",
        files={"image": ("sample.jpg", _image_bytes(), "image/jpeg")},
    )


def test_qari_response_schema_rejects_missing_required_fields():
    with pytest.raises(KeyError):
        OcrService._normalize_qari({"word": "كتاب", "confidence": 0.9}, 0.1)

    with pytest.raises(ValueError):
        OcrService._normalize_qari(
            {"word": "كتاب", "harakat": "كِتَابٌ", "confidence": 1.1, "latency_sec": 0.1},
            0.1,
        )


def test_qari_normalization_removes_diacritics_from_word_raw():
    result = OcrService._normalize_qari(
        {"word": "كِتَابٌ", "harakat": "كِتَابٌ", "confidence": 0.9, "latency_sec": 0.2},
        0.3,
    )
    assert result["word_raw"] == "كتاب"
    assert result["harakat"] == "كِتَابٌ"


def test_recognize_orchestrates_qari_then_local_nllb(monkeypatch):
    _patch_no_cache(monkeypatch)
    monkeypatch.setattr(recognize_endpoint.ocr_service, "extract_text", _qari_success)
    monkeypatch.setattr(
        recognize_endpoint,
        "translate_arabic_to_indonesian_with_metadata",
        _translation_success,
    )

    response = _post_image()

    assert response.status_code == 200
    body = response.json()
    assert body["data"]["word_raw"] == "كتاب اختبار"
    assert body["data"]["harakat"] == "كِتَابُ اخْتِبَارٍ"
    assert body["data"]["harakat_status"] == "vocalized"
    assert body["data"]["translation"] == "Buku uji."
    assert body["data"]["confidence_score"] == 0.91
    assert body["data"]["translation_status"] == "translated"
    assert body["meta"]["translation_input_variant"] == "word_raw"
    assert body["meta"]["latency"]["ocr_inference_sec"] == 1.1
    assert body["meta"]["latency"]["translation_inference_sec"] == 0.29


def test_recognize_rejects_invalid_image_before_upstream_calls(monkeypatch):
    async def should_not_run(*_args, **_kwargs):
        raise AssertionError("OCR must not be called for an invalid image")

    monkeypatch.setattr(recognize_endpoint.ocr_service, "extract_text", should_not_run)
    response = client.post(
        "/api/v1/recognize",
        files={"image": ("bad.jpg", b"not-an-image", "image/jpeg")},
    )
    assert response.status_code == 400
    assert response.json()["error_code"] == "INVALID_IMAGE"


def test_recognize_rejects_empty_ocr_text_without_translation(monkeypatch):
    async def empty_ocr(*_args, **_kwargs):
        return {**await _qari_success(), "word_raw": "", "harakat": ""}

    async def should_not_translate(*_args, **_kwargs):
        raise AssertionError("Blank OCR output must not be translated")

    monkeypatch.setattr(recognize_endpoint.ocr_service, "extract_text", empty_ocr)
    monkeypatch.setattr(recognize_endpoint, "translate_arabic_to_indonesian_with_metadata", should_not_translate)
    response = _post_image()
    assert response.status_code == 422
    assert response.json()["error_code"] == "NO_ARABIC_TEXT"


def test_recognize_propagates_ocr_timeout(monkeypatch):
    async def timeout(*_args, **_kwargs):
        raise AppError("OCR_TIMEOUT")

    monkeypatch.setattr(recognize_endpoint.ocr_service, "extract_text", timeout)
    response = _post_image()
    assert response.status_code == 504
    assert response.json()["error_code"] == "OCR_TIMEOUT"


def test_recognize_propagates_ocr_unavailable(monkeypatch):
    async def unavailable(*_args, **_kwargs):
        raise AppError("OCR_UNAVAILABLE")

    monkeypatch.setattr(recognize_endpoint.ocr_service, "extract_text", unavailable)
    response = _post_image()
    assert response.status_code == 503
    assert response.json()["error_code"] == "OCR_UNAVAILABLE"


def test_recognize_returns_explicit_partial_result_on_translation_timeout(monkeypatch):
    _patch_no_cache(monkeypatch)

    async def timeout(*_args, **_kwargs):
        raise AppError("TRANSLATION_TIMEOUT")

    monkeypatch.setattr(recognize_endpoint.ocr_service, "extract_text", _qari_success)
    monkeypatch.setattr(recognize_endpoint, "translate_arabic_to_indonesian_with_metadata", timeout)
    response = _post_image()

    assert response.status_code == 207
    body = response.json()
    assert body["status"] == "partial_success"
    assert body["data"]["word_raw"] == "كتاب اختبار"
    assert body["data"]["translation"] == ""
    assert body["data"]["translation_status"] == "unavailable"
    assert body["data"]["translation_error_code"] == "TRANSLATION_TIMEOUT"


def test_recognize_returns_explicit_partial_result_on_translation_unavailable(monkeypatch):
    _patch_no_cache(monkeypatch)

    async def unavailable(*_args, **_kwargs):
        raise AppError("TRANSLATION_UNAVAILABLE")

    monkeypatch.setattr(recognize_endpoint.ocr_service, "extract_text", _qari_success)
    monkeypatch.setattr(recognize_endpoint, "translate_arabic_to_indonesian_with_metadata", unavailable)
    response = _post_image()

    assert response.status_code == 207
    assert response.json()["data"]["translation_error_code"] == "TRANSLATION_UNAVAILABLE"


def test_recognize_returns_explicit_partial_result_on_invalid_translation_response(monkeypatch):
    _patch_no_cache(monkeypatch)

    async def invalid_response(*_args, **_kwargs):
        raise AppError("TRANSLATION_INVALID_RESPONSE")

    monkeypatch.setattr(recognize_endpoint.ocr_service, "extract_text", _qari_success)
    monkeypatch.setattr(recognize_endpoint, "translate_arabic_to_indonesian_with_metadata", invalid_response)
    response = _post_image()

    assert response.status_code == 207
    assert response.json()["data"]["translation_error_code"] == "TRANSLATION_INVALID_RESPONSE"
