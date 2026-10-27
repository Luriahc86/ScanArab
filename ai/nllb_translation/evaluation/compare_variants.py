"""Opt-in direct experiments for diacritics, beam search, and diagnostic context."""

from __future__ import annotations

import argparse
import csv
import json
import statistics
import time
from pathlib import Path

try:
    from .dataset import load_vocabulary
    from .local_experiment import LocalExperimentRunner
    from .metrics import likely_non_indonesian, normalize_formatting, normalized_exact_match, raw_exact_match, summarize_exact_matches
except ImportError:  # pragma: no cover - documented direct CLI path.
    from dataset import load_vocabulary
    from local_experiment import LocalExperimentRunner
    from metrics import likely_non_indonesian, normalize_formatting, normalized_exact_match, raw_exact_match, summarize_exact_matches


MODULE_DIR = Path(__file__).resolve().parent
DEFAULT_MODEL_PATH = MODULE_DIR.parent / "models" / "nllb-200-distilled-600M"


def timed_translate(runner: LocalExperimentRunner, text: str, num_beams: int, max_new_tokens: int) -> tuple[str, float]:
    started = time.perf_counter()
    translated = runner.translate(text, num_beams=num_beams, max_new_tokens=max_new_tokens)
    return translated, round(time.perf_counter() - started, 4)


def _row(sample, prediction: str, latency: float, *, variant: str, num_beams: int) -> dict[str, object]:
    return {
        "id": sample.identifier,
        "variant": variant,
        "num_beams": num_beams,
        "arabic": sample.arabic,
        "reference_indonesian": "|".join(sample.reference_indonesian),
        "predicted_text": prediction,
        "normalized_prediction": normalize_formatting(prediction),
        "raw_exact_match": raw_exact_match(prediction, sample.reference_indonesian),
        "normalized_exact_match": normalized_exact_match(prediction, sample.reference_indonesian),
        "exact_match": normalized_exact_match(prediction, sample.reference_indonesian),
        "likely_non_indonesian": likely_non_indonesian(prediction),
        "semantic_review": "needs_review",
        "review_notes": "",
        "latency_sec": latency,
        "latency_type": "internal_inference",
        "status": "ok",
    }


def run_diacritics(runner: LocalExperimentRunner, samples, max_new_tokens: int) -> list[dict[str, object]]:
    rows: list[dict[str, object]] = []
    for sample in samples:
        for variant, source in (("plain", sample.arabic), ("diacritized", sample.arabic_diacritized)):
            prediction, latency = timed_translate(runner, source, 1, max_new_tokens)
            row = _row(sample, prediction, latency, variant=variant, num_beams=1)
            row["arabic"] = source
            rows.append(row)
    return rows


def run_decoding(runner: LocalExperimentRunner, samples, max_new_tokens: int) -> list[dict[str, object]]:
    rows: list[dict[str, object]] = []
    for sample in samples:
        for beams, variant in ((1, "greedy_baseline"), (2, "beam_2"), (4, "beam_4")):
            prediction, latency = timed_translate(runner, sample.arabic, beams, max_new_tokens)
            rows.append(_row(sample, prediction, latency, variant=variant, num_beams=beams))
    return rows


def load_context_cases(path: Path) -> list[dict[str, str]]:
    with path.open("r", encoding="utf-8", newline="") as handle:
        rows = list(csv.DictReader(handle))
    if not rows:
        raise ValueError("Context dataset is empty.")
    return rows


def run_context(runner: LocalExperimentRunner, cases: list[dict[str, str]], max_new_tokens: int) -> list[dict[str, object]]:
    rows: list[dict[str, object]] = []
    for case in cases:
        references = tuple(part.strip() for part in case["reference_indonesian"].split("|") if part.strip())
        for variant in ("standalone", "context"):
            source = case[variant]
            prediction, latency = timed_translate(runner, source, 1, max_new_tokens)
            rows.append(
                {
                    "id": case["id"],
                    "variant": variant,
                    "num_beams": 1,
                    "arabic": source,
                    "reference_indonesian": "|".join(references),
                    "predicted_text": prediction,
                    "normalized_prediction": normalize_formatting(prediction),
                    "raw_exact_match": raw_exact_match(prediction, references),
                    "normalized_exact_match": normalized_exact_match(prediction, references),
                    "exact_match": normalized_exact_match(prediction, references),
                    "likely_non_indonesian": likely_non_indonesian(prediction),
                    "semantic_review": "needs_review",
                    "review_notes": "",
                    "latency_sec": latency,
                    "latency_type": "internal_inference",
                    "status": "ok",
                }
            )
    return rows


def write_rows(rows: list[dict[str, object]], output: Path) -> None:
    output.parent.mkdir(parents=True, exist_ok=True)
    with output.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=list(rows[0]))
        writer.writeheader()
        writer.writerows(rows)


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Run controlled local NLLB quality experiments.")
    parser.add_argument("experiment", choices=("diacritics", "decoding", "context"))
    parser.add_argument("--dataset", type=Path, default=MODULE_DIR / "data" / "vocabulary_50.csv")
    parser.add_argument("--context-dataset", type=Path, default=MODULE_DIR / "data" / "context_cases.csv")
    parser.add_argument("--model-path", type=Path, default=DEFAULT_MODEL_PATH)
    parser.add_argument("--output", type=Path)
    parser.add_argument("--limit", type=int, default=50)
    parser.add_argument("--max-new-tokens", type=int, default=32)
    parser.add_argument("--confirm-live-run", action="store_true", help="Required before loading and querying the model.")
    args = parser.parse_args(argv)
    if args.limit < 1 or args.max_new_tokens < 1:
        parser.error("--limit and --max-new-tokens must be positive.")
    if not args.confirm_live_run:
        parser.error("Refusing local inference without --confirm-live-run.")
    if args.output is None:
        names = {
            "diacritics": "diacritics_results.csv",
            "decoding": "decoding_comparison.csv",
            "context": "context_results.csv",
        }
        args.output = MODULE_DIR / "results" / names[args.experiment]
    return args


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    runner = LocalExperimentRunner(args.model_path)
    if args.experiment == "context":
        rows = run_context(runner, load_context_cases(args.context_dataset), args.max_new_tokens)
    else:
        samples = load_vocabulary(args.dataset)[: args.limit]
        rows = (
            run_diacritics(runner, samples, args.max_new_tokens)
            if args.experiment == "diacritics"
            else run_decoding(runner, samples, args.max_new_tokens)
        )
    write_rows(rows, args.output)
    successful_latencies = [float(row["latency_sec"]) for row in rows if row["status"] == "ok"]
    summary = {
        "experiment": args.experiment,
        "model_path": str(args.model_path.resolve()),
        "generation": {"max_new_tokens": args.max_new_tokens, "sampling": False},
        **summarize_exact_matches(rows),
        "average_internal_latency_sec": round(statistics.mean(successful_latencies), 4) if successful_latencies else None,
    }
    args.output.with_suffix(".summary.json").write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
