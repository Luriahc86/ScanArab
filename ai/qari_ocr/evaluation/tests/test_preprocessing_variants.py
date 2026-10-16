from pathlib import Path

from PIL import Image

from evaluation.prepare_preprocessing_variants import VARIANT_NAMES, create_variants


def test_preprocessing_variants_preserve_filenames_and_dimensions(tmp_path: Path) -> None:
    source_directory = tmp_path / "images"
    source_directory.mkdir()
    image = Image.new("RGB", (200, 169), "white")
    image.putpixel((20, 20), (80, 80, 80))
    image.save(source_directory / "sample.jpg", "JPEG")

    output_directory = tmp_path / "variants"
    manifest = create_variants(source_directory, output_directory)

    assert manifest["image_count"] == 1
    assert manifest["variants"] == list(VARIANT_NAMES)
    for variant in VARIANT_NAMES:
        output = output_directory / variant / "sample.jpg"
        assert output.is_file()
        with Image.open(output) as prepared:
            assert prepared.size == (200, 169)
