import io

import pytest
from fastapi.testclient import TestClient
from PIL import Image

import main
from qari_service import InvalidInferenceResponse, ModelServerTimeout, ModelServerUnavailable
from schemas import OCRResponse


def _image_bytes(image_format: str) -> bytes:
    content = io.BytesIO()
    Image.new("RGB", (40, 20), "white").save(content, image_format)
    return content.getvalue()


class FakeQariService:
    def __init__(self, *_args, **_kwargs):
        pass

    def check_ready(self) -> bool:
        return True

    def run_qari(self, _path) -> OCRResponse:
        return OCRResponse(word="كتاب", harakat="كِتاب", confidence=0.9, latency_sec=1.25)


@pytest.fixture
def client(monkeypatch: pytest.MonkeyPatch):
    monkeypatch.setattr(main, "QariService", FakeQariService)
    with TestClient(main.app) as test_client:
        yield test_client


def test_root_and_health(client: TestClient) -> None:
    assert client.get("/").json() == {"message": "QARI OCR API is running"}
    assert client.get("/health").json() == {"status": "ok"}


def test_ready(client: TestClient) -> None:
    assert client.get("/ready").json() == {"status": "ready", "model_server": "ready"}


@pytest.mark.parametrize(
    ("filename", "content_type", "image_format"),
    [("scan.jpg", "image/jpeg", "JPEG"), ("scan.png", "image/png", "PNG"), ("scan.webp", "image/webp", "WEBP")],
)
def test_recognize_accepted_formats(client: TestClient, filename: str, content_type: str, image_format: str) -> None:
    response = client.post("/recognize", files={"image": (filename, _image_bytes(image_format), content_type)})
    assert response.status_code == 200
    assert response.json()["word"] == "كتاب"


def test_invalid_empty_and_unsupported_uploads(client: TestClient) -> None:
    assert client.post("/recognize", files={"image": ("a.jpg", b"", "image/jpeg")}).status_code == 400
    assert client.post("/recognize", files={"image": ("a.txt", b"text", "text/plain")}).status_code == 415
    assert client.post("/recognize", files={"image": ("a.jpg", b"bad", "image/jpeg")}).status_code == 400


def test_oversized_upload_is_rejected_before_inference(client: TestClient) -> None:
    response = client.post("/recognize", files={"image": ("large.jpg", b"x" * (5 * 1024 * 1024 + 1), "image/jpeg")})
    assert response.status_code == 413


def test_not_ready_returns_503(monkeypatch: pytest.MonkeyPatch) -> None:
    class NotReadyService(FakeQariService):
        def check_ready(self) -> bool:
            return False

    monkeypatch.setattr(main, "QariService", NotReadyService)
    with TestClient(main.app) as client:
        assert client.get("/ready").status_code == 503


@pytest.mark.parametrize(
    ("exception", "expected_status"),
    [(ModelServerUnavailable("down"), 503), (ModelServerTimeout("slow"), 504), (InvalidInferenceResponse("bad"), 502)],
)
def test_model_errors_are_safe(monkeypatch: pytest.MonkeyPatch, exception: Exception, expected_status: int) -> None:
    class ErrorService(FakeQariService):
        def run_qari(self, _path):
            raise exception

    monkeypatch.setattr(main, "QariService", ErrorService)
    with TestClient(main.app) as client:
        response = client.post("/recognize", files={"image": ("a.jpg", _image_bytes("JPEG"), "image/jpeg")})
    assert response.status_code == expected_status
    assert "down" not in response.text and "slow" not in response.text and "bad" not in response.text


def test_backend_predict_adapter(client: TestClient) -> None:
    response = client.post("/predict", files={"image": ("a.jpg", _image_bytes("JPEG"), "image/jpeg")})
    assert response.status_code == 200
    assert response.json() == {"harakat": "كِتاب", "confidence": 0.9, "word_raw": "كتاب"}
