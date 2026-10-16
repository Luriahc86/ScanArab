"""Unicode-safe OCR metrics without a third-party edit-distance dependency."""

from __future__ import annotations

import re
import unicodedata
from collections.abc import Sequence


WHITESPACE = re.compile(r"\s+")


def normalize_text(value: str) -> str:
    """Normalize to NFC, collapse all whitespace to one space, and trim it.

    This intentionally does not remove diacritics, tatweel, punctuation, or letters.
    """
    return WHITESPACE.sub(" ", unicodedata.normalize("NFC", value)).strip()


def levenshtein_distance(reference: Sequence[str], hypothesis: Sequence[str]) -> int:
    """Return edit distance using O(min(len(reference), len(hypothesis))) memory."""
    if len(reference) < len(hypothesis):
        reference, hypothesis = hypothesis, reference
    previous = list(range(len(hypothesis) + 1))
    for reference_index, reference_item in enumerate(reference, start=1):
        current = [reference_index]
        for hypothesis_index, hypothesis_item in enumerate(hypothesis, start=1):
            substitution = previous[hypothesis_index - 1] + (reference_item != hypothesis_item)
            current.append(min(
                previous[hypothesis_index] + 1,
                current[hypothesis_index - 1] + 1,
                substitution,
            ))
        previous = current
    return previous[-1]


def character_error_rate(reference: str, hypothesis: str) -> tuple[int, int, float]:
    reference_chars = list(normalize_text(reference))
    distance = levenshtein_distance(reference_chars, list(normalize_text(hypothesis)))
    denominator = len(reference_chars)
    return distance, denominator, distance / denominator if denominator else 0.0


def word_error_rate(reference: str, hypothesis: str) -> tuple[int, int, float]:
    normalized_reference = normalize_text(reference)
    normalized_hypothesis = normalize_text(hypothesis)
    reference_words = normalized_reference.split(" ") if normalized_reference else []
    hypothesis_words = normalized_hypothesis.split(" ") if normalized_hypothesis else []
    distance = levenshtein_distance(reference_words, hypothesis_words)
    denominator = len(reference_words)
    return distance, denominator, distance / denominator if denominator else 0.0
