import pytest

from config import Settings
from exceptions import LocalModelNotFound
from local_client import LocalNLLBTranslationClient
from translation_backends import HuggingFaceTranslationBackend, build_translation_backend
from translation_service import TranslationService


def test_backend_selection_is_explicit(tmp_path) -> None:
    assert isinstance(build_translation_backend(Settings(nllb_backend="hf", hf_token="hf_test")), HuggingFaceTranslationBackend)
    local = build_translation_backend(
        Settings(nllb_backend="local", nllb_model_path=str(tmp_path / "missing"))
    )
    assert isinstance(local, LocalNLLBTranslationClient)


def test_local_startup_failure_is_reported_by_ready_and_translate(tmp_path) -> None:
    settings = Settings(nllb_backend="local", nllb_model_path=str(tmp_path / "missing"))
    service = TranslationService(settings)
    service.startup()

    with pytest.raises(LocalModelNotFound):
        service.readiness()
    with pytest.raises(LocalModelNotFound):
        service.translate("كتاب", "arb_Arab", "ind_Latn")
