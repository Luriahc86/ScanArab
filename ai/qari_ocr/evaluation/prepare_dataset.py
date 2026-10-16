"""Select and extract a deterministic 50-image validation subset from a local tar archive."""

from __future__ import annotations

import argparse
import csv
import io
import json
import random
import re
import tarfile
import unicodedata
from dataclasses import dataclass
from pathlib import Path
from typing import Any

from PIL import Image

try:
    from .paths import GENERAL_BASELINE_ROOT
except ImportError:  # Enables: python evaluation/prepare_dataset.py
    from paths import GENERAL_BASELINE_ROOT


DATASET_SOURCE = "https://huggingface.co/datasets/medyas/arabic-ocr-printed-500k"
TARGET_SIZE = (200, 169)
WHITESPACE_PATTERN = re.compile(r"\s+")


@dataclass(frozen=True)
class GroundTruthRecord:
    path: str
    logical_gt: str

    @property
    def filename(self) -> str:
        return Path(self.path).name


def logical_word_count(text: str) -> int:
    """Count logical-GT tokens after the same NFC/whitespace treatment as metrics."""
    normalized = WHITESPACE_PATTERN.sub(" ", unicodedata.normalize("NFC", text)).strip()
    return len(normalized.split(" ")) if normalized else 0


def filter_by_word_count(
    records: list[GroundTruthRecord],
    minimum: int | None = None,
    maximum: int | None = None,
) -> list[GroundTruthRecord]:
    """Keep records whose logical ground truth has an inclusive token count."""
    if minimum is not None and minimum <= 0:
        raise ValueError("minimum word count must be positive.")
    if maximum is not None and maximum <= 0:
        raise ValueError("maximum word count must be positive.")
    if minimum is not None and maximum is not None and minimum > maximum:
        raise ValueError("minimum word count cannot exceed maximum word count.")
    return [
        record
        for record in records
        if (minimum is None or logical_word_count(record.logical_gt) >= minimum)
        and (maximum is None or logical_word_count(record.logical_gt) <= maximum)
    ]


def is_arabic_text_only(text: str) -> bool:
    """Allow Arabic letters, diacritics, whitespace, and punctuation; reject digits and other scripts."""
    normalized = unicodedata.normalize("NFC", text).strip()
    if not normalized:
        return False
    has_arabic_letter = False
    for character in normalized:
        category = unicodedata.category(character)
        if category.startswith("L"):
            if "ARABIC" not in unicodedata.name(character, ""):
                return False
            has_arabic_letter = True
        elif category.startswith("N"):
            return False
        elif character.isspace() or category.startswith(("M", "P")):
            continue
        else:
            return False
    return has_arabic_letter


def filter_by_arabic_text(records: list[GroundTruthRecord]) -> list[GroundTruthRecord]:
    """Keep only labels made of Arabic text, marks, whitespace, and punctuation."""
    return [record for record in records if is_arabic_text_only(record.logical_gt)]


def _find_tar_member(archive: tarfile.TarFile, member_name: str) -> tarfile.TarInfo:
    for member in archive:
        if member.name == member_name or Path(member.name).name == member_name:
            return member
    raise ValueError(f"Archive does not contain {member_name!r}.")


def read_validation_ground_truth(archive_path: Path) -> list[GroundTruthRecord]:
    """Read validation logical labels only; no archive image is extracted here."""
    records: list[GroundTruthRecord] = []
    with tarfile.open(archive_path, "r:*") as archive:
        member = _find_tar_member(archive, "gt_logical.jsonl")
        source = archive.extractfile(member)
        if source is None:
            raise ValueError("Could not read gt_logical.jsonl from the archive.")
        with io.TextIOWrapper(source, encoding="utf-8") as lines:
            for line_number, line in enumerate(lines, start=1):
                try:
                    raw: dict[str, Any] = json.loads(line)
                    path = str(raw["path"])
                    logical_gt = str(raw["logical_gt"])
                except (json.JSONDecodeError, KeyError, TypeError) as exc:
                    raise ValueError(f"Invalid gt_logical.jsonl record at line {line_number}.") from exc
                if Path(path).name.startswith("val_"):
                    if not logical_gt:
                        raise ValueError(f"Validation label is empty for {path}.")
                    records.append(GroundTruthRecord(path=path, logical_gt=logical_gt))
    if not records:
        raise ValueError("No validation records (val_*.jpg) were found in gt_logical.jsonl.")
    return records


def resize_with_white_padding(image_bytes: bytes, target_size: tuple[int, int] = TARGET_SIZE) -> Image.Image:
    """Fit an image into an exact white canvas without upscaling smaller inputs."""
    with Image.open(io.BytesIO(image_bytes)) as source:
        image = source.convert("RGB")
        source_width, source_height = image.size
        scale = min(target_size[0] / source_width, target_size[1] / source_height, 1.0)
        if scale < 1.0:
            resized = image.resize(
                (round(source_width * scale), round(source_height * scale)),
                Image.Resampling.LANCZOS,
            )
        else:
            resized = image.copy()
    canvas = Image.new("RGB", target_size, "white")
    offset = ((target_size[0] - resized.width) // 2, (target_size[1] - resized.height) // 2)
    canvas.paste(resized, offset)
    return canvas


def _extract_selected_images(
    archive_path: Path,
    selected_records: list[GroundTruthRecord],
    images_directory: Path,
) -> None:
    by_path = {record.path: record for record in selected_records}
    extracted: set[str] = set()
    with tarfile.open(archive_path, "r:*") as archive:
        for member in archive:
            record = by_path.get(member.name)
            if record is None:
                continue
            source = archive.extractfile(member)
            if source is None:
                raise ValueError(f"Could not read selected image {member.name}.")
            output = images_directory / record.filename
            resize_with_white_padding(source.read()).save(output, "JPEG", quality=95)
            extracted.add(record.path)
    missing = sorted(set(by_path) - extracted)
    if missing:
        raise ValueError(f"Archive is missing {len(missing)} selected image(s), e.g. {missing[0]!r}.")


def _validate_subset(records: list[GroundTruthRecord], images_directory: Path, sample_size: int) -> None:
    if len(records) != sample_size or len({record.filename for record in records}) != sample_size:
        raise ValueError("The selected validation subset is not unique or has the wrong size.")
    for record in records:
        image_path = images_directory / record.filename
        if not image_path.is_file():
            raise ValueError(f"Selected image was not written: {image_path.name}.")
        with Image.open(image_path) as image:
            if image.size != TARGET_SIZE:
                raise ValueError(f"Invalid prepared size for {image_path.name}: {image.size}.")
        if not record.logical_gt:
            raise ValueError(f"Missing logical ground truth for {record.filename}.")


def prepare_dataset(
    archive_path: Path,
    output_directory: Path,
    sample_size: int = 50,
    seed: int = 42,
    min_words: int | None = None,
    max_words: int | None = None,
    arabic_text_only: bool = False,
) -> list[GroundTruthRecord]:
    """Create a reproducible validation subset while extracting only the selected images."""
    if sample_size <= 0:
        raise ValueError("sample_size must be positive.")
    if not archive_path.is_file():
        raise FileNotFoundError(f"Dataset archive was not found: {archive_path}")

    validation_records = filter_by_word_count(read_validation_ground_truth(archive_path), min_words, max_words)
    if arabic_text_only:
        validation_records = filter_by_arabic_text(validation_records)
    if len(validation_records) < sample_size:
        filtered = min_words is not None or max_words is not None or arabic_text_only
        scope = " after the selection filters" if filtered else ""
        raise ValueError(f"Only {len(validation_records)} validation labels are available{scope}; need {sample_size}.")
    selected = sorted(random.Random(seed).sample(validation_records, sample_size), key=lambda item: item.filename)

    data_directory = output_directory / "data"
    images_directory = data_directory / "images"
    images_directory.mkdir(parents=True, exist_ok=True)
    _extract_selected_images(archive_path, selected, images_directory)
    _validate_subset(selected, images_directory, sample_size)

    with (data_directory / "ground_truth.csv").open("w", newline="", encoding="utf-8") as output:
        writer = csv.DictWriter(output, fieldnames=["filename", "ground_truth", "original_path"])
        writer.writeheader()
        writer.writerows({
            "filename": record.filename,
            "ground_truth": record.logical_gt,
            "original_path": record.path,
        } for record in selected)

    metadata = {
        "dataset_source": DATASET_SOURCE,
        "archive_name": archive_path.name,
        "selection_split": "validation (val_*.jpg)",
        "selection_seed": seed,
        "sample_size": sample_size,
        "selection_word_count": {
            "minimum": min_words,
            "maximum": max_words,
            "normalization": "Unicode NFC; all whitespace collapsed to one space; leading/trailing whitespace removed",
        },
        "selection_text_policy": {
            "arabic_text_only": arabic_text_only,
            "definition": "Arabic letters, Arabic marks, whitespace, and punctuation only; digits and all non-Arabic scripts excluded.",
        },
        "ground_truth_field": "logical_gt",
        "target_size": {"width": TARGET_SIZE[0], "height": TARGET_SIZE[1]},
        "resize_policy": "LANCZOS downscale only; centered white padding; no upscale",
        "selected_samples": [
            {"filename": record.filename, "original_path": record.path, "ground_truth": record.logical_gt}
            for record in selected
        ],
    }
    (data_directory / "dataset_metadata.json").write_text(
        json.dumps(metadata, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    return selected


def main() -> int:
    parser = argparse.ArgumentParser(description="Prepare deterministic Arabic OCR validation images from a local tar.")
    parser.add_argument("archive", type=Path, help="Local arabic_ocr_printed_v1.tar; it is never downloaded by this script.")
    parser.add_argument(
        "--output-dir",
        type=Path,
        default=GENERAL_BASELINE_ROOT,
        help="Generated artifact directory (default: evaluation/artifacts/general_50).",
    )
    parser.add_argument("--sample-size", type=int, default=50)
    parser.add_argument("--seed", type=int, default=42)
    parser.add_argument("--min-words", type=int, help="Inclusive minimum number of logical-GT words.")
    parser.add_argument("--max-words", type=int, help="Inclusive maximum number of logical-GT words.")
    parser.add_argument(
        "--arabic-text-only",
        action="store_true",
        help="Keep Arabic text only; labels containing digits or non-Arabic letters are excluded.",
    )
    args = parser.parse_args()
    selected = prepare_dataset(
        args.archive,
        args.output_dir,
        args.sample_size,
        args.seed,
        args.min_words,
        args.max_words,
        args.arabic_text_only,
    )
    print(f"Prepared {len(selected)} validation images in {args.output_dir / 'data' / 'images'}.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
