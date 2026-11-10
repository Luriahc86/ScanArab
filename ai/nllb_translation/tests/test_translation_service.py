import pytest

from config import Settings
from exceptions import InvalidTranslationInput, MissingHuggingFaceToken
from translation_service import TranslationService


class FakeClient:
    def __init__(self, translated_text: str = "buku") -> None:
        self.translated_text = translated_text
        self.calls = []

    def translate(self, text: str, src_lang: str, tgt_lang: str) -> str:
        self.calls.append((text, src_lang, tgt_lang))
        return self.translated_text


def test_service_returns_actual_adapter_text_and_preserves_source() -> None:
    fake_client = FakeClient()
    service = TranslationService(Settings(hf_token="hf_test"), client=fake_client)
    result = service.translate("كِتَابٌ", "arb_Arab", "ind_Latn")
    assert result.source_text == "كِتَابٌ"
    assert result.translated_text == "buku"
    assert fake_client.calls == [("كِتَابٌ", "arb_Arab", "ind_Latn")]


def test_service_rejects_wrong_language_direction_and_long_input() -> None:
    service = TranslationService(Settings(hf_token="hf_test", nllb_max_input_chars=3), client=FakeClient())
    with pytest.raises(InvalidTranslationInput):
        service.translate("كتاب", "arb_Arab", "eng_Latn")
    with pytest.raises(InvalidTranslationInput):
        service.translate("كتاب", "arb_Arab", "ind_Latn")


def test_readiness_requires_token_without_calling_provider() -> None:
    service = TranslationService(Settings(hf_token=""), client=FakeClient())
    with pytest.raises(MissingHuggingFaceToken):
        service.readiness()
