import io
import pytest
from PIL import Image

from app.services.image_service import (
    apply_clahe_contrast_enhancement,
    fix_exif_orientation,
    is_valid_image,
    preprocess_image_for_ocr,
    resize_keep_aspect_ratio,
)


def create_sample_image_bytes(width: int, height: int, format: str = "JPEG", mode: str = "RGB") -> bytes:
    img = Image.new(mode, (width, height), color=(200, 150, 100))
    buf = io.BytesIO()
    img.save(buf, format=format)
    return buf.getvalue()


def test_is_valid_image_with_valid_and_invalid_bytes():
    jpeg_bytes = create_sample_image_bytes(200, 200, "JPEG")
    png_bytes = create_sample_image_bytes(200, 200, "PNG")
    corrupt_bytes = b"not an image at all random string"

    assert is_valid_image(jpeg_bytes) is True
    assert is_valid_image(png_bytes) is True
    assert is_valid_image(corrupt_bytes) is False
    assert is_valid_image(b"") is False


def test_resize_keep_aspect_ratio():
    # 1. Gambar lebih besar dari max_dim harus diperkecil menjaga rasio
    large_img = Image.new("RGB", (2560, 1440), color="white")
    resized = resize_keep_aspect_ratio(large_img, max_dim=1280)
    assert resized.size == (1280, 720)

    # 2. Gambar tinggi (portrait)
    tall_img = Image.new("RGB", (1000, 2000), color="white")
    resized_tall = resize_keep_aspect_ratio(tall_img, max_dim=1000)
    assert resized_tall.size == (500, 1000)

    # 3. Gambar yang sudah kecil tidak boleh di-upscale
    small_img = Image.new("RGB", (640, 480), color="white")
    not_resized = resize_keep_aspect_ratio(small_img, max_dim=1280)
    assert not_resized.size == (640, 480)


def test_clahe_contrast_enhancement():
    img = Image.new("RGB", (300, 300), color=(128, 128, 128))
    enhanced = apply_clahe_contrast_enhancement(img)

    assert enhanced.size == (300, 300)
    assert enhanced.mode == "RGB"


def test_preprocess_image_for_ocr_pipeline():
    # Simulasi foto berukuran besar dari smartphone Android (misal 2400x1600)
    orig_bytes = create_sample_image_bytes(2400, 1600, "JPEG")

    processed_bytes, meta = preprocess_image_for_ocr(
        orig_bytes,
        max_dim=1280,
        jpeg_quality=85,
        enhance_contrast=False,
    )

    assert isinstance(processed_bytes, bytes)
    assert len(processed_bytes) > 0
    assert is_valid_image(processed_bytes) is True

    # Dimensi harus 1280x853 (rasio aspek terawat)
    assert meta["processed_dimensions"] == (1280, 853)
    assert meta["original_dimensions"] == (2400, 1600)
    assert meta["content_type"] == "image/jpeg"
    assert meta["processed_size_bytes"] == len(processed_bytes)
    assert meta["bytes_saved"] > 0
    assert meta["ratio_saved_pct"] > 0


def test_preprocess_image_converts_rgba_to_rgb():
    # Format PNG dengan transparansi (RGBA) harus otomatis dikonversi ke RGB JPEG
    rgba_bytes = create_sample_image_bytes(500, 500, "PNG", mode="RGBA")

    processed_bytes, meta = preprocess_image_for_ocr(
        rgba_bytes,
        max_dim=1280,
        jpeg_quality=85,
    )

    with Image.open(io.BytesIO(processed_bytes)) as out_img:
        assert out_img.mode == "RGB"
        assert out_img.format == "JPEG"
