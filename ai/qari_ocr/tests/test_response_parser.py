from pathlib import Path

import pytest

from config import Settings
from qari_service import InvalidInferenceResponse, QariService, extract_json_output


def test_extract_json_output_uses_last_valid_ocr_object() -> None:
    text = 'intro {"wrong": true} output {"word":"كِتاب","harakat":"كِتاب","confidence":0.8}'
    assert extract_json_output(text) == {"word": "كِتاب", "harakat": "كِتاب", "confidence": 0.8}


def test_extract_json_output_returns_none_for_invalid_json() -> None:
    assert extract_json_output('{"word": "كتاب", "harakat": }') is None


def test_invalid_confidence_is_not_silently_invented(tmp_path: Path, monkeypatch: pytest.MonkeyPatch) -> None:
    image_path = tmp_path / "image.jpg"
    from PIL import Image

    Image.new("RGB", (20, 20), "white").save(image_path)

    class Response:
        def raise_for_status(self) -> None:
            pass

        def json(self):
            return {"choices": [{"message": {"content": '{"word":"كتاب","harakat":"كِتاب","confidence":1.4}'}}]}

    monkeypatch.setattr("qari_service.requests.post", lambda *args, **kwargs: Response())
    service = QariService(Settings())
    with pytest.raises(InvalidInferenceResponse, match="outside"):
        service.run_qari(image_path)
    assert not (tmp_path / "image.jpg_resized.jpg").exists()
