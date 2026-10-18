"""Dataset loading and validation for manually curated vocabulary references."""

from __future__ import annotations

import csv
from dataclasses import dataclass
from pathlib import Path


REQUIRED_COLUMNS = {
    "id",
    "arabic",
    "arabic_diacritized",
    "reference_indonesian",
    "category",
}


@dataclass(frozen=True)
class VocabularySample:
    identifier: str
    arabic: str
    arabic_diacritized: str
    reference_indonesian: tuple[str, ...]
    category: str
    reference_status: str
    reference_notes: str


def _split_references(value: str) -> tuple[str, ...]:
    references = tuple(part.strip() for part in value.split("|") if part.strip())
    if not references:
        raise ValueError("reference_indonesian must contain at least one translation.")
    return references


def load_vocabulary(path: Path, expected_count: int | None = 50) -> list[VocabularySample]:
    """Load a CSV without invoking any translation model or external service."""
    with path.open("r", encoding="utf-8", newline="") as handle:
        reader = csv.DictReader(handle)
        if reader.fieldnames is None or not REQUIRED_COLUMNS.issubset(reader.fieldnames):
            missing = REQUIRED_COLUMNS.difference(reader.fieldnames or [])
            raise ValueError(f"Dataset is missing required columns: {', '.join(sorted(missing))}")
        rows = list(reader)

    if expected_count is not None and len(rows) != expected_count:
        raise ValueError(f"Expected {expected_count} rows, found {len(rows)}.")

    identifiers: set[str] = set()
    samples: list[VocabularySample] = []
    for row_number, row in enumerate(rows, start=2):
        identifier = (row.get("id") or "").strip()
        arabic = (row.get("arabic") or "").strip()
        diacritized = (row.get("arabic_diacritized") or "").strip()
        category = (row.get("category") or "").strip()
        if not identifier or identifier in identifiers or not arabic or not diacritized or not category:
            raise ValueError(f"Invalid or duplicate dataset value at CSV row {row_number}.")
        identifiers.add(identifier)
        samples.append(
            VocabularySample(
                identifier=identifier,
                arabic=arabic,
                arabic_diacritized=diacritized,
                reference_indonesian=_split_references(row.get("reference_indonesian") or ""),
                category=category,
                reference_status=(row.get("reference_status") or "needs_review").strip(),
                reference_notes=(row.get("reference_notes") or "").strip(),
            )
        )
    return samples
