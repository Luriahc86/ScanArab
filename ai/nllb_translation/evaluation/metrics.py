"""Transparent formatting and exact-match metrics for short translations."""

from __future__ import annotations

import re
import unicodedata
from collections.abc import Iterable


_WHITESPACE = re.compile(r"\s+")
_SPACE_BEFORE_PUNCTUATION = re.compile(r"\s+([,.;:!?])")
_TERMINAL_PUNCTUATION = re.compile(r"[.。!?]+$")
_ENGLISH_MARKERS = {"pencil", "house", "book", "school", "car", "teacher", "student", "food", "water"}
SEMANTIC_LABELS = {
    "correct",
    "acceptable_alternative",
    "partially_correct",
    "incorrect",
    "needs_review",
}
_SEMANTIC_SCORES = {
    "correct": 3,
    "acceptable_alternative": 3,
    "partially_correct": 2,
    "incorrect": 1,
}


def normalize_formatting(value: str) -> str:
    """Apply only documented presentation cleanup; punctuation is never removed."""
    normalized = unicodedata.normalize("NFC", value)
    normalized = _WHITESPACE.sub(" ", normalized).strip()
    return _SPACE_BEFORE_PUNCTUATION.sub(r"\1", normalized)


def normalize_vocabulary(value: str) -> str:
    """Normalize presentation differences for vocabulary matching, not semantic scoring."""
    normalized = normalize_formatting(value).casefold()
    return _TERMINAL_PUNCTUATION.sub("", normalized).strip()


def raw_exact_match(prediction: str, references: Iterable[str]) -> bool:
    """Match literal output to any literal reference without normalization."""
    return prediction in set(references)


def normalized_exact_match(prediction: str, references: Iterable[str]) -> bool:
    """Match vocabulary outputs after documented non-semantic cleanup."""
    candidate = normalize_vocabulary(prediction)
    return candidate in {normalize_vocabulary(reference) for reference in references}


def exact_match(prediction: str, references: Iterable[str]) -> bool:
    """Compatibility alias for prior callers; new code should name its metric explicitly."""
    return normalized_exact_match(prediction, references)


def canonical_semantic_label(value: object) -> str:
    """Accept legacy title case labels but store only the documented machine-safe labels."""
    normalized = str(value or "").strip().casefold().replace(" ", "_")
    if normalized not in SEMANTIC_LABELS:
        return "needs_review"
    return normalized


def semantic_is_accepted(label: object) -> bool:
    return canonical_semantic_label(label) in {"correct", "acceptable_alternative"}


def semantic_is_reviewed(label: object) -> bool:
    return canonical_semantic_label(label) != "needs_review"


def semantic_score(label: object) -> int | None:
    return _SEMANTIC_SCORES.get(canonical_semantic_label(label))


def likely_non_indonesian(prediction: str) -> bool:
    """Return a conservative review signal, not a language-identification verdict."""
    words = set(re.findall(r"[a-zA-Z]+", normalize_formatting(prediction).casefold()))
    return bool(words.intersection(_ENGLISH_MARKERS))


def summarize_exact_matches(rows: Iterable[dict[str, object]]) -> dict[str, float | int]:
    values = list(rows)
    successful = [row for row in values if row.get("status") == "ok"]
    raw_matches = sum(str(row.get("raw_exact_match")).casefold() in {"true", "1"} for row in successful)
    normalized_matches = sum(
        str(row.get("normalized_exact_match", row.get("exact_match"))).casefold() in {"true", "1"}
        for row in successful
    )
    reviewed = [row for row in successful if semantic_is_reviewed(row.get("semantic_review"))]
    accepted = sum(semantic_is_accepted(row.get("semantic_review")) for row in reviewed)
    return {
        "total_rows": len(values),
        "successful_rows": len(successful),
        "failed_rows": len(values) - len(successful),
        "raw_exact_matches": raw_matches,
        "raw_exact_match_accuracy": raw_matches / len(successful) if successful else 0.0,
        "normalized_exact_matches": normalized_matches,
        "normalized_exact_match_accuracy": normalized_matches / len(successful) if successful else 0.0,
        "reviewed_rows": len(reviewed),
        "review_coverage": len(reviewed) / len(successful) if successful else 0.0,
        "semantic_accepted_rows": accepted,
        "semantic_accuracy": accepted / len(reviewed) if reviewed else None,
    }
