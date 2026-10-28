import io
import pytest
from fastapi.testclient import TestClient
from PIL import Image

from app.api.v1.endpoints import recognize as recognize_endpoint
from app.db.init_db import init_db
from app.db.seed import seed_if_empty
from app.main import app

init_db()
seed_if_empty()

client = TestClient(app)


def test_root_endpoint():
    res = client.get("/")
    assert res.status_code == 200
    assert "MufradatAR" in res.json()["message"]


def test_recognize_with_valid_image(monkeypatch):
    async def fake_extract_text(*_args, **_kwargs):
        """Keep this endpoint test independent from a running QARI service."""
        return {
            "word_raw": "اختبار",
            "harakat": "اختبار",
            "harakat_status": "no_diacritics",
            "confidence": 0.95,
            "phonetic": "ikhtibar",
            "part_of_speech": "noun",
            "http_latency_sec": None,
            "inference_latency_sec": None,
        }

    monkeypatch.setattr(recognize_endpoint.ocr_service, "extract_text", fake_extract_text)

    # Buat dummy citra JPEG berukuran 1600x1200
    img = Image.new("RGB", (1600, 1200), color=(240, 240, 240))
    buf = io.BytesIO()
    img.save(buf, format="JPEG", quality=90)
    img_bytes = buf.getvalue()

    response = client.post(
        "/api/v1/recognize",
        files={"image": ("sample.jpg", img_bytes, "image/jpeg")},
        data={"enable_translation": "false"},
    )

    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "success"
    assert "data" in data
    assert "meta" in data
    # Pastikan metadata preprocessing tercatat
    assert "image_dimensions" in data["meta"]
    assert "image_bytes_saved" in data["meta"]
    assert data["meta"]["image_dimensions"] == [1280, 960]


def test_recognize_rejects_corrupted_image():
    # Mengirim file text acak dengan mime image/jpeg
    corrupted_bytes = b"corrupted random data that is not a real image"

    response = client.post(
        "/api/v1/recognize",
        files={"image": ("corrupted.jpg", corrupted_bytes, "image/jpeg")},
    )

    assert response.status_code == 400
    data = response.json()
    assert data["status"] == "error"
    assert data["error_code"] == "INVALID_IMAGE"


def test_recognize_rejects_non_image_mime():
    response = client.post(
        "/api/v1/recognize",
        files={"image": ("doc.txt", b"plain text content", "text/plain")},
    )

    assert response.status_code == 400
    data = response.json()
    assert data["status"] == "error"
    assert data["error_code"] == "INVALID_IMAGE"


def test_translate_offline_fallback():
    response = client.post(
        "/api/v1/translate",
        json={"text": "كتاب"},
    )

    assert response.status_code == 200
    data = response.json()
    assert data["status"] == "success"
    assert data["data"]["translated_text"].lower() == "buku"
