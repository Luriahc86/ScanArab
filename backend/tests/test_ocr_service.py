import asyncio
import httpx
import pytest

from app.core.config import settings
from app.core.errors import AppError
from app.services.ocr_service import OcrService


def configure_transport(monkeypatch, handler):
    monkeypatch.setattr(settings, "ML_SERVICE_URL", "http://ml.local/")
    monkeypatch.setattr(settings, "ML_PREDICT_PATH", "/predict")
    monkeypatch.setattr(settings, "ML_HEALTH_PATH", "/ready")
    monkeypatch.setattr(settings, "ML_API_KEY", "test-only-key")
    original = httpx.AsyncClient
    transport = httpx.MockTransport(handler)
    monkeypatch.setattr(httpx, "AsyncClient", lambda **kw: original(transport=transport, **kw))


def test_ml_request_and_readiness_contract(monkeypatch):
    def handler(request):
        assert request.headers["X-API-Key"] == "test-only-key"
        if request.method == "GET":
            assert request.url.path == "/ready"
            return httpx.Response(200)
        assert request.url.path == "/predict"
        assert b'name="image"' in request.content
        return httpx.Response(200, json={"harakat": "كِتَابٌ", "confidence": 0.9})
    configure_transport(monkeypatch, handler)
    service = OcrService()
    assert asyncio.run(service.check_health()) == "ready"
    result = asyncio.run(service.extract_text(b"test-image", "scan.jpg", "image/jpeg"))
    assert result["word_raw"] == "كتاب"
    assert result["confidence"] == 0.9


@pytest.mark.parametrize("mode,code", [("timeout", "OCR_TIMEOUT"), ("offline", "OCR_UNAVAILABLE"), ("malformed", "OCR_UNAVAILABLE")])
def test_ml_failure_has_no_silent_mock_fallback(monkeypatch, mode, code):
    def handler(request):
        if mode == "timeout":
            raise httpx.ReadTimeout("slow", request=request)
        if mode == "offline":
            return httpx.Response(503)
        return httpx.Response(200, json={"unknown": "data"})
    configure_transport(monkeypatch, handler)
    with pytest.raises(AppError) as error:
        asyncio.run(OcrService().extract_text(b"image", "scan.jpg", "image/jpeg"))
    assert error.value.error_code == code
