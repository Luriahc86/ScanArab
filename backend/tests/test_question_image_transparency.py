import io

from PIL import Image

from app.services import question_image_service as images


def test_transparent_png_retains_alpha_and_resizes(tmp_path, monkeypatch):
    monkeypatch.setattr(images, "UPLOAD_ROOT", tmp_path)
    original = Image.new("RGBA", (1600, 800), (0, 0, 0, 0))
    original.paste((255, 0, 0, 255), (400, 200, 1200, 600))
    data = io.BytesIO()
    original.save(data, format="PNG")
    path = images.save_image(123, data.getvalue())
    assert path.endswith(".png")
    with Image.open(tmp_path / path) as saved:
        assert saved.mode == "RGBA"
        assert saved.size == (1024, 512)
        assert saved.getpixel((0, 0))[3] == 0
        assert saved.getpixel((512, 256))[3] == 255


def test_opaque_image_is_still_saved_as_jpeg(tmp_path, monkeypatch):
    monkeypatch.setattr(images, "UPLOAD_ROOT", tmp_path)
    data = io.BytesIO()
    Image.new("RGB", (80, 40), (255, 0, 0)).save(data, format="JPEG")
    path = images.save_image(456, data.getvalue())
    assert path.endswith(".jpg")
    with Image.open(tmp_path / path) as saved:
        assert saved.format == "JPEG"
