from types import SimpleNamespace

import pytest

from config import Settings
from exceptions import (
    MissingHuggingFaceToken,
    TranslationModelUnavailable,
    TranslationRateLimited,
)
from hf_client import HuggingFaceTranslationClient


def _settings(**overrides) -> Settings:
    values = {"hf_token": "hf_test_token", "nllb_max_retries": 0}
    values.update(overrides)
    return Settings(**values)


def test_client_uses_sdk_languages_and_preserves_unicode() -> None:
    calls = []

    class FakeClient:
        def translation(self, text, **kwargs):
            calls.append((text, kwargs))
            return SimpleNamespace(translation_text="buku")

    factory_kwargs = {}

    def factory(**kwargs):
        factory_kwargs.update(kwargs)
        return FakeClient()

    client = HuggingFaceTranslationClient(_settings(), client_factory=factory)
    assert client.translate("كِتَابٌ", "arb_Arab", "ind_Latn") == "buku"
    assert factory_kwargs["model"] == "facebook/nllb-200-distilled-600M"
    assert factory_kwargs["provider"] == "hf-inference"
    assert calls == [("كِتَابٌ", {"model": "facebook/nllb-200-distilled-600M", "src_lang": "arb_Arab", "tgt_lang": "ind_Latn"})]


def test_client_requires_token_before_creating_sdk_client() -> None:
    client = HuggingFaceTranslationClient(Settings(hf_token=""), client_factory=lambda **_kwargs: None)
    with pytest.raises(MissingHuggingFaceToken):
        client.translate("كتاب", "arb_Arab", "ind_Latn")


def test_client_maps_rate_limit_and_model_unavailability() -> None:
    class UpstreamError(Exception):
        def __init__(self, status_code: int):
            self.response = SimpleNamespace(status_code=status_code)

    class RateLimitedClient:
        def translation(self, *_args, **_kwargs):
            raise UpstreamError(429)

    class MissingModelClient:
        def translation(self, *_args, **_kwargs):
            raise UpstreamError(404)

    with pytest.raises(TranslationRateLimited):
        HuggingFaceTranslationClient(_settings(), client_factory=lambda **_kwargs: RateLimitedClient()).translate(
            "كتاب", "arb_Arab", "ind_Latn"
        )
    with pytest.raises(TranslationModelUnavailable):
        HuggingFaceTranslationClient(_settings(), client_factory=lambda **_kwargs: MissingModelClient()).translate(
            "كتاب", "arb_Arab", "ind_Latn"
        )


def test_client_retries_transient_connection_error() -> None:
    sleeps = []

    class FlakyClient:
        def __init__(self):
            self.calls = 0

        def translation(self, *_args, **_kwargs):
            self.calls += 1
            if self.calls == 1:
                raise ConnectionError("offline")
            return {"translation_text": "buku"}

    fake_client = FlakyClient()
    client = HuggingFaceTranslationClient(
        _settings(nllb_max_retries=1, nllb_retry_backoff_sec=0.25),
        client_factory=lambda **_kwargs: fake_client,
        sleep=sleeps.append,
    )
    assert client.translate("كتاب", "arb_Arab", "ind_Latn") == "buku"
    assert fake_client.calls == 2
    assert sleeps == [0.25]
