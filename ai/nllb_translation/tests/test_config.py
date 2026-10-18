from pydantic import ValidationError

from config import Settings


def test_settings_reads_expected_defaults_without_exposing_token() -> None:
    settings = Settings(hf_token="hf_secret", nllb_api_port=8002)
    assert settings.has_hf_token is True
    assert settings.nllb_model_id == "facebook/nllb-200-distilled-600M"
    assert str(settings.hf_token) == "**********"


def test_settings_rejects_non_http_endpoint() -> None:
    try:
        Settings(nllb_endpoint_url="not-a-url")
    except ValidationError as error:
        assert "NLLB_ENDPOINT_URL" in str(error)
    else:
        raise AssertionError("Expected endpoint validation to fail.")
