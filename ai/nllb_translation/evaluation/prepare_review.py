"""Derive review-ready metrics from immutable baseline and diacritics result CSV files."""

from __future__ import annotations

import argparse
import csv
import json
from pathlib import Path

try:
    from .metrics import (
        canonical_semantic_label,
        likely_non_indonesian,
        normalize_formatting,
        normalized_exact_match,
        raw_exact_match,
        semantic_score,
        summarize_exact_matches,
    )
except ImportError:  # pragma: no cover - documented direct CLI path.
    from metrics import (
        canonical_semantic_label,
        likely_non_indonesian,
        normalize_formatting,
        normalized_exact_match,
        raw_exact_match,
        semantic_score,
        summarize_exact_matches,
    )


MODULE_DIR = Path(__file__).resolve().parent


def load_csv(path: Path) -> list[dict[str, str]]:
    with path.open("r", encoding="utf-8", newline="") as handle:
        return list(csv.DictReader(handle))


def references_from_row(row: dict[str, str]) -> tuple[str, ...]:
    return tuple(reference.strip() for reference in row["reference_indonesian"].split("|") if reference.strip())


def enrich_rows(rows: list[dict[str, str]]) -> list[dict[str, object]]:
    """Copy raw records and append metrics; source rows are never altered."""
    enriched: list[dict[str, object]] = []
    for raw in rows:
        row: dict[str, object] = dict(raw)
        prediction = raw.get("predicted_text", "")
        references = references_from_row(raw)
        row["normalized_prediction"] = normalize_formatting(prediction)
        row["raw_exact_match"] = raw_exact_match(prediction, references)
        row["normalized_exact_match"] = normalized_exact_match(prediction, references)
        # Compatibility column remains a normalized metric in new derived files.
        row["exact_match"] = row["normalized_exact_match"]
        row["likely_non_indonesian"] = likely_non_indonesian(prediction)
        row["semantic_review"] = canonical_semantic_label(raw.get("semantic_review"))
        row["review_notes"] = raw.get("review_notes", "")
        enriched.append(row)
    return enriched


def pair_rows(baseline: list[dict[str, object]], diacritics: list[dict[str, object]]) -> list[dict[str, object]]:
    by_id = {str(row["id"]): row for row in diacritics}
    if len(by_id) != len(diacritics):
        raise ValueError("Diacritics result IDs must be unique.")
    paired: list[dict[str, object]] = []
    for plain in baseline:
        identifier = str(plain["id"])
        diacritized = by_id.pop(identifier, None)
        if diacritized is None:
            raise ValueError(f"Diacritics results do not contain ID {identifier}.")
        paired.append(
            {
                "id": identifier,
                "arabic_plain": plain.get("arabic", ""),
                "arabic_diacritized": diacritized.get("arabic", ""),
                "reference_indonesian": plain.get("reference_indonesian", ""),
                "baseline_prediction": plain.get("predicted_text", ""),
                "baseline_raw_exact_match": plain.get("raw_exact_match", False),
                "baseline_normalized_exact_match": plain.get("normalized_exact_match", False),
                "baseline_latency_sec": plain.get("latency_sec", ""),
                "baseline_semantic_review": canonical_semantic_label(plain.get("semantic_review")),
                "baseline_review_notes": plain.get("review_notes", ""),
                "diacritics_prediction": diacritized.get("predicted_text", ""),
                "diacritics_raw_exact_match": diacritized.get("raw_exact_match", False),
                "diacritics_normalized_exact_match": diacritized.get("normalized_exact_match", False),
                "diacritics_latency_sec": diacritized.get("latency_sec", ""),
                "diacritics_semantic_review": canonical_semantic_label(diacritized.get("semantic_review")),
                "diacritics_review_notes": diacritized.get("review_notes", ""),
                "paired_outcome": "unreviewed",
            }
        )
    if by_id:
        raise ValueError(f"Diacritics contains unmatched IDs: {', '.join(sorted(by_id))}")
    return paired


def paired_semantic_summary(rows: list[dict[str, object]]) -> dict[str, int | float]:
    counts = {"improvement": 0, "regression": 0, "unchanged": 0, "unreviewed": 0}
    for row in rows:
        plain_score = semantic_score(row.get("baseline_semantic_review"))
        diacritized_score = semantic_score(row.get("diacritics_semantic_review"))
        if plain_score is None or diacritized_score is None:
            outcome = "unreviewed"
        elif diacritized_score > plain_score:
            outcome = "improvement"
        elif diacritized_score < plain_score:
            outcome = "regression"
        else:
            outcome = "unchanged"
        row["paired_outcome"] = outcome
        counts[outcome] += 1
    reviewed_pairs = len(rows) - counts["unreviewed"]
    return {
        **counts,
        "total_pairs": len(rows),
        "reviewed_pairs": reviewed_pairs,
        "paired_review_coverage": reviewed_pairs / len(rows) if rows else 0.0,
    }


def write_csv(rows: list[dict[str, object]], path: Path, *, overwrite: bool) -> None:
    if path.exists() and not overwrite:
        raise FileExistsError(f"Refusing to overwrite {path}; use --overwrite-derived only after preserving review edits.")
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=list(rows[0]) if rows else [])
        writer.writeheader()
        writer.writerows(rows)


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Prepare derived metrics and a manual-review comparison without model inference.")
    parser.add_argument("--results-dir", type=Path, default=MODULE_DIR / "results")
    parser.add_argument("--overwrite-derived", action="store_true")
    return parser.parse_args(argv)


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    baseline_source = args.results_dir / "baseline_results.csv"
    diacritics_source = args.results_dir / "diacritics_results.csv"
    if not baseline_source.is_file() or not diacritics_source.is_file():
        raise SystemExit("Both baseline_results.csv and diacritics_results.csv are required; source files are not modified.")
    baseline = enrich_rows(load_csv(baseline_source))
    diacritics = enrich_rows(load_csv(diacritics_source))
    paired = pair_rows(baseline, diacritics)
    paired_summary = paired_semantic_summary(paired)
    write_csv(baseline, args.results_dir / "baseline_results_metrics.csv", overwrite=args.overwrite_derived)
    write_csv(diacritics, args.results_dir / "diacritics_results_metrics.csv", overwrite=args.overwrite_derived)
    write_csv(paired, args.results_dir / "paired_diacritics_comparison.csv", overwrite=args.overwrite_derived)
    summary = {
        "baseline": summarize_exact_matches(baseline),
        "diacritics": summarize_exact_matches(diacritics),
        "paired_diacritics": paired_summary,
        "source_files_preserved": [str(baseline_source), str(diacritics_source)],
    }
    (args.results_dir / "metric_preparation_summary.json").write_text(
        json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8"
    )
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
