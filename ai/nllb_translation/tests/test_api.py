from fastapi.testclient import TestClient

from config import Settings
from exceptions import TranslationRateLimited
from main import create_app
from translation_service import TranslationResult, TranslationService


class FakeService:
    def startup(self) -> None:
        return None

    def shutdown(self) -> None:
        return None

    def readiness(self):
        return {
            "status": "configured",
            "provider_status": "not_verified",
            "provider": "hf-inference",
            "backend": "hf",
            "model": "facebook/nllb-200-distilled-600M",
            "endpoint_configured": False,
            "model_loaded": False,
            "device": None,
        }

    def translate(self, text: str, src_lang: str, tgt_lang: str) -> TranslationResult:
        return TranslationResult(
            source_text=text,
            translated_text="buku",
            src_lang=src_lang,
            tgt_lang=tgt_lang,
            model="facebook/nllb-200-distilled-600M",
            latency_sec=0.1234,
        )


def _client(service=None) -> TestClient:
    app = create_app(service=service or FakeService(), settings=Settings(hf_token="hf_test"))
    return TestClient(app, raise_server_exceptions=False)


def test_root_health_ready_and_translate_contract() -> None:
    with _client() as client:
        assert client.get("/").json() == {"message": "NLLB translation API is running"}
        assert client.get("/health").json() == {"status": "ok"}
        assert client.get("/ready").json()["provider_status"] == "not_verified"
        response = client.post("/translate", json={"text": "كِتَابٌ"})
    assert response.status_code == 200
    assert response.json() == {
        "source_text": "كِتَابٌ",
        "translated_text": "buku",
        "src_lang": "arb_Arab",
        "tgt_lang": "ind_Latn",
        "model": "facebook/nllb-200-distilled-600M",
        "latency_sec": 0.1234,
    }


def test_api_rejects_empty_text_and_invalid_language() -> None:
    with _client() as client:
        blank = client.post("/translate", json={"text": "   "})
        wrong_language = client.post("/translate", json={"text": "كتاب", "src_lang": "eng_Latn"})
    assert blank.status_code == 422
    assert blank.json()["error_code"] == "VALIDATION_ERROR"
    assert wrong_language.status_code == 422


def test_api_maps_provider_errors_without_details() -> None:
    class RateLimitedService(FakeService):
        def translate(self, *_args, **_kwargs):
            raise TranslationRateLimited("private upstream detail")

    with _client(RateLimitedService()) as client:
        response = client.post("/translate", json={"text": "كتاب"})
    assert response.status_code == 429
    assert response.json() == {
        "error_code": "TRANSLATION_RATE_LIMITED",
        "message": "Translation provider rate limit was reached.",
        "errors": None,
    }


def test_api_reports_local_startup_failure_through_ready(tmp_path) -> None:
    settings = Settings(nllb_backend="local", nllb_model_path=str(tmp_path / "missing"))
    app = create_app(service=TranslationService(settings), settings=settings)
    with TestClient(app, raise_server_exceptions=False) as client:
        response = client.get("/ready")
    assert response.status_code == 503
    assert response.json()["error_code"] == "LOCAL_MODEL_NOT_FOUND"
