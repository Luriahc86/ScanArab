from pathlib import Path

import pytest

from evaluation.dataset import load_vocabulary


DATASET = Path(__file__).parents[1] / "data" / "vocabulary_50.csv"


def test_vocabulary_dataset_has_50_unique_samples_and_alternatives() -> None:
    samples = load_vocabulary(DATASET)
    assert len(samples) == 50
    assert len({sample.identifier for sample in samples}) == 50
    assert next(sample for sample in samples if sample.identifier == "6").reference_indonesian == ("siswa", "murid")


def test_dataset_validation_rejects_wrong_count(tmp_path) -> None:
    path = tmp_path / "small.csv"
    path.write_text(
        "id,arabic,arabic_diacritized,reference_indonesian,category\n1,كتاب,كِتَابٌ,buku,school\n",
        encoding="utf-8",
    )
    with pytest.raises(ValueError, match="Expected 50 rows"):
        load_vocabulary(path)
