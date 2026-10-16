import io
import json
import tarfile
from pathlib import Path

from PIL import Image

from evaluation.prepare_dataset import (
    TARGET_SIZE,
    GroundTruthRecord,
    filter_by_arabic_text,
    filter_by_word_count,
    logical_word_count,
    prepare_dataset,
    resize_with_white_padding,
)


def _jpeg_bytes(size: tuple[int, int]) -> bytes:
    content = io.BytesIO()
    Image.new("RGB", size, "black").save(content, "JPEG")
    return content.getvalue()


def _add_bytes(archive: tarfile.TarFile, name: str, value: bytes) -> None:
    member = tarfile.TarInfo(name)
    member.size = len(value)
    archive.addfile(member, io.BytesIO(value))


def test_resize_preserves_aspect_ratio_without_upscaling() -> None:
    prepared = resize_with_white_padding(_jpeg_bytes((100, 50)))
    assert prepared.size == TARGET_SIZE
    assert prepared.getpixel((0, 0)) == (255, 255, 255)


def test_prepare_extracts_only_seeded_validation_subset(tmp_path: Path) -> None:
    archive_path = tmp_path / "dataset.tar"
    labels = "\n".join(json.dumps({"path": f"images/val_{index}.jpg", "logical_gt": f"نص {index}"}) for index in range(3))
    with tarfile.open(archive_path, "w") as archive:
        _add_bytes(archive, "gt_logical.jsonl", labels.encode("utf-8"))
        for index in range(3):
            _add_bytes(archive, f"images/val_{index}.jpg", _jpeg_bytes((400, 100)))
        _add_bytes(archive, "images/train_0.jpg", _jpeg_bytes((400, 100)))

    selected = prepare_dataset(archive_path, tmp_path / "evaluation", sample_size=2, seed=42)
    assert len(selected) == 2
    prepared_images = list((tmp_path / "evaluation" / "data" / "images").glob("*.jpg"))
    assert len(prepared_images) == 2
    assert all(Image.open(image).size == TARGET_SIZE for image in prepared_images)
    metadata = json.loads((tmp_path / "evaluation" / "data" / "dataset_metadata.json").read_text(encoding="utf-8"))
    assert metadata["selection_seed"] == 42


def test_word_count_filter_uses_nfc_and_collapsed_whitespace() -> None:
    records = [
        GroundTruthRecord("images/val_1.jpg", "كلمة"),
        GroundTruthRecord("images/val_2.jpg", "كلمة   ثانية"),
        GroundTruthRecord("images/val_3.jpg", "كلمة\tثانية\nثالثة"),
        GroundTruthRecord("images/val_4.jpg", "كلمة ثانية ثالثة رابعة"),
    ]
    assert logical_word_count("كلمة\tثانية\nثالثة") == 3
    assert [record.filename for record in filter_by_word_count(records, 1, 3)] == [
        "val_1.jpg", "val_2.jpg", "val_3.jpg",
    ]


def test_arabic_text_filter_excludes_digits_and_non_arabic_letters() -> None:
    records = [
        GroundTruthRecord("images/val_arabic.jpg", "العربية، جميلة"),
        GroundTruthRecord("images/val_diacritics.jpg", "كِتاب"),
        GroundTruthRecord("images/val_number.jpg", "2026"),
        GroundTruthRecord("images/val_latin.jpg", "miracula mundi،"),
        GroundTruthRecord("images/val_mixed.jpg", "كتاب A"),
    ]
    assert [record.filename for record in filter_by_arabic_text(records)] == [
        "val_arabic.jpg", "val_diacritics.jpg",
    ]
