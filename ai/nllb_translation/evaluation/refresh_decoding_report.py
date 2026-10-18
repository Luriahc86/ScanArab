"""Rebuild a decoding report from stored predictions without loading the NLLB model."""

from __future__ import annotations

import argparse
import csv
from pathlib import Path

try:
    from .decoding_experiment import analyze_changes, collect_change_cases, summarize_configuration, write_report
except ImportError:  # pragma: no cover - documented direct CLI path.
    from decoding_experiment import analyze_changes, collect_change_cases, summarize_configuration, write_report


MODULE_DIR = Path(__file__).resolve().parent


def _as_bool(value: object) -> bool:
    return str(value).casefold() in {"true", "1"}


def load_predictions(path: Path) -> list[dict[str, object]]:
    with path.open("r", encoding="utf-8", newline="") as handle:
        rows = list(csv.DictReader(handle))
    for row in rows:
        row["num_beams"] = int(row["num_beams"])
        row["raw_exact_match"] = _as_bool(row["raw_exact_match"])
        row["normalized_exact_match"] = _as_bool(row["normalized_exact_match"])
        if row.get("latency_sec"):
            row["latency_sec"] = float(row["latency_sec"])
    return rows


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Refresh decoding report from existing CSV; no model inference occurs.")
    parser.add_argument("--output-dir", type=Path, default=MODULE_DIR / "results")
    parser.add_argument("--startup-sec", type=float, required=True, help="Recorded startup time from the completed experiment.")
    args = parser.parse_args(argv)
    rows = load_predictions(args.output_dir / "decoding_predictions.csv")
    write_report(
        args.output_dir / "decoding_report.md",
        args.startup_sec,
        summarize_configuration(rows),
        analyze_changes(rows),
        collect_change_cases(rows),
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
