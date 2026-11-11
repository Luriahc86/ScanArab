import io
from pathlib import Path

from PIL import Image

from qari_service import preprocess_image, remove_harakat


def _make_image(path: Path, size: tuple[int, int] = (1200, 400)) -> None:
    Image.new("RGB", size, "white").save(path, "PNG")


def test_remove_harakat() -> None:
    assert remove_harakat("كِتَابٌ") == "كتاب"


def test_preprocessing_uses_300_pixel_bound_and_preserves_aspect_ratio(tmp_path: Path) -> None:
    source = tmp_path / "arabic.png"
    _make_image(source)
    processed = preprocess_image(source)

    with Image.open(processed) as output:
        assert output.format == "JPEG"
        assert output.size == (300, 100)



def test_preprocessing_upscales_small_images_without_distortion(tmp_path: Path) -> None:
    source = tmp_path / "small.png"
    _make_image(source, (100, 50))
    processed = preprocess_image(source)
    with Image.open(processed) as output:
        assert output.size == (300, 150)


def test_preprocessing_upscales_small_portrait_images(tmp_path: Path) -> None:
    source = tmp_path / "portrait.png"
    _make_image(source, (40, 100))
    processed = preprocess_image(source)
    with Image.open(processed) as output:
        assert output.size == (120, 300)


def test_preprocessing_rejects_invalid_image(tmp_path: Path) -> None:
    source = tmp_path / "not-an-image.jpg"
    source.write_bytes(b"not an image")

    try:
        preprocess_image(source)
    except Exception as exc:
        assert "valid image" in str(exc)
    else:
        raise AssertionError("An invalid upload should be rejected")
