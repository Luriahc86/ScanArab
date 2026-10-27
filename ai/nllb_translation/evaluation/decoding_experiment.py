"""Controlled six-way local decoding experiment; production decoding is never changed."""

from __future__ import annotations

import argparse
import csv
import json
import statistics
import time
from collections import defaultdict
from pathlib import Path

try:
    from .dataset import VocabularySample, load_vocabulary
    from .local_experiment import LocalExperimentRunner
    from .metrics import (
        canonical_semantic_label,
        likely_non_indonesian,
        normalize_formatting,
        normalized_exact_match,
        raw_exact_match,
        semantic_is_accepted,
        semantic_is_reviewed,
    )
except ImportError:  # pragma: no cover - documented direct CLI path.
    from dataset import VocabularySample, load_vocabulary
    from local_experiment import LocalExperimentRunner
    from metrics import (
        canonical_semantic_label,
        likely_non_indonesian,
        normalize_formatting,
        normalized_exact_match,
        raw_exact_match,
        semantic_is_accepted,
        semantic_is_reviewed,
    )


MODULE_DIR = Path(__file__).resolve().parent
DEFAULT_MODEL_PATH = MODULE_DIR.parent / "models" / "nllb-200-distilled-600M"
CONFIGURATIONS = (
    ("plain", "greedy", 1),
    ("plain", "beam_2", 2),
    ("plain", "beam_4", 4),
    ("diacritized", "greedy", 1),
    ("diacritized", "beam_2", 2),
    ("diacritized", "beam_4", 4),
)


def validate_num_beams(num_beams: int) -> int:
    if num_beams not in {1, 2, 4}:
        raise ValueError("Only controlled decoding values 1, 2, and 4 are supported.")
    return num_beams


def percentile_95(values: list[float]) -> float | None:
    if not values:
        return None
    ordered = sorted(values)
    return ordered[min(len(ordered) - 1, max(0, int((len(ordered) * 0.95 + 0.999999)) - 1))]


def _source(sample: VocabularySample, input_variant: str) -> str:
    return sample.arabic_diacritized if input_variant == "diacritized" else sample.arabic


def run_experiment(
    runner: LocalExperimentRunner,
    samples: list[VocabularySample],
    *,
    max_new_tokens: int,
) -> tuple[list[dict[str, object]], float]:
    """Run all six configs with one loaded model and a single unmeasured warmup."""
    startup_started = time.perf_counter()
    runner.load()
    startup_sec = round(time.perf_counter() - startup_started, 4)
    # Warmup is intentionally excluded so every recorded configuration is warm and comparable.
    runner.translate(samples[0].arabic, num_beams=1, max_new_tokens=max_new_tokens)

    rows: list[dict[str, object]] = []
    for input_variant, decoding, num_beams in CONFIGURATIONS:
        validate_num_beams(num_beams)
        for sample in samples:
            source = _source(sample, input_variant)
            started = time.perf_counter()
            try:
                prediction = runner.translate(source, num_beams=num_beams, max_new_tokens=max_new_tokens)
                latency = round(time.perf_counter() - started, 4)
                rows.append(
                    {
                        "id": sample.identifier,
                        "input_variant": input_variant,
                        "decoding": decoding,
                        "num_beams": num_beams,
                        "arabic": source,
                        "reference_indonesian": "|".join(sample.reference_indonesian),
                        "predicted_text": prediction,
                        "normalized_prediction": normalize_formatting(prediction),
                        "raw_exact_match": raw_exact_match(prediction, sample.reference_indonesian),
                        "normalized_exact_match": normalized_exact_match(prediction, sample.reference_indonesian),
                        "likely_non_indonesian": likely_non_indonesian(prediction),
                        "semantic_review": "needs_review",
                        "review_notes": "",
                        "latency_sec": latency,
                        "latency_type": "internal_inference_warm",
                        "status": "ok",
                        "error": "",
                    }
                )
            except Exception as error:
                rows.append(
                    {
                        "id": sample.identifier,
                        "input_variant": input_variant,
                        "decoding": decoding,
                        "num_beams": num_beams,
                        "arabic": source,
                        "reference_indonesian": "|".join(sample.reference_indonesian),
                        "predicted_text": "",
                        "normalized_prediction": "",
                        "raw_exact_match": False,
                        "normalized_exact_match": False,
                        "likely_non_indonesian": False,
                        "semantic_review": "needs_review",
                        "review_notes": "",
                        "latency_sec": "",
                        "latency_type": "internal_inference_warm",
                        "status": "failed",
                        "error": f"{type(error).__name__}: {error}",
                    }
                )
    return rows, startup_sec


def summarize_configuration(rows: list[dict[str, object]]) -> list[dict[str, object]]:
    grouped: dict[tuple[str, str, int], list[dict[str, object]]] = defaultdict(list)
    for row in rows:
        grouped[(str(row["input_variant"]), str(row["decoding"]), int(row["num_beams"]))].append(row)
    summaries: list[dict[str, object]] = []
    for (input_variant, decoding, num_beams), group in grouped.items():
        successful = [row for row in group if row["status"] == "ok"]
        latencies = [float(row["latency_sec"]) for row in successful]
        reviewed = [row for row in successful if semantic_is_reviewed(row["semantic_review"])]
        summaries.append(
            {
                "input_variant": input_variant,
                "decoding": decoding,
                "num_beams": num_beams,
                "total_samples": len(group),
                "successful_translations": len(successful),
                "raw_exact_matches": sum(bool(row["raw_exact_match"]) for row in successful),
                "raw_exact_match_accuracy": sum(bool(row["raw_exact_match"]) for row in successful) / len(successful) if successful else 0.0,
                "normalized_exact_matches": sum(bool(row["normalized_exact_match"]) for row in successful),
                "normalized_exact_match_accuracy": sum(bool(row["normalized_exact_match"]) for row in successful) / len(successful) if successful else 0.0,
                "average_latency_sec": round(statistics.mean(latencies), 4) if latencies else None,
                "median_latency_sec": round(statistics.median(latencies), 4) if latencies else None,
                "p95_latency_sec": round(percentile_95(latencies), 4) if percentile_95(latencies) is not None else None,
                "maximum_latency_sec": round(max(latencies), 4) if latencies else None,
                "semantic_review_coverage": len(reviewed) / len(successful) if successful else 0.0,
                "human_validated_semantic_accuracy": (
                    sum(semantic_is_accepted(row["semantic_review"]) for row in reviewed) / len(reviewed) if reviewed else None
                ),
            }
        )
    return sorted(summaries, key=lambda row: (str(row["input_variant"]), int(row["num_beams"])))


def analyze_changes(rows: list[dict[str, object]]) -> dict[str, dict[str, int]]:
    grouped: dict[tuple[str, str], dict[str, dict[str, object]]] = defaultdict(dict)
    for row in rows:
        if row["status"] == "ok":
            grouped[(str(row["input_variant"]), str(row["id"]))][str(row["decoding"])] = row
    analysis: dict[str, dict[str, int]] = {}
    for input_variant in ("plain", "diacritized"):
        counts = {"beam_2_corrects_normalized_mismatch": 0, "beam_4_corrects_normalized_mismatch": 0,
                  "beam_2_introduces_normalized_mismatch": 0, "beam_4_introduces_normalized_mismatch": 0,
                  "beam_2_unchanged_output": 0, "beam_4_unchanged_output": 0}
        for (variant, _identifier), predictions in grouped.items():
            if variant != input_variant or "greedy" not in predictions:
                continue
            greedy = predictions["greedy"]
            for beam_name in ("beam_2", "beam_4"):
                beam = predictions.get(beam_name)
                if beam is None:
                    continue
                if not bool(greedy["normalized_exact_match"]) and bool(beam["normalized_exact_match"]):
                    counts[f"{beam_name}_corrects_normalized_mismatch"] += 1
                if bool(greedy["normalized_exact_match"]) and not bool(beam["normalized_exact_match"]):
                    counts[f"{beam_name}_introduces_normalized_mismatch"] += 1
                if greedy["predicted_text"] == beam["predicted_text"]:
                    counts[f"{beam_name}_unchanged_output"] += 1
        analysis[input_variant] = counts
    return analysis


def collect_change_cases(rows: list[dict[str, object]]) -> dict[str, dict[str, dict[str, list[dict[str, object]]]]]:
    """Return recorded prediction examples; labels remain normalized-match signals, not semantic claims."""
    grouped: dict[tuple[str, str], dict[str, dict[str, object]]] = defaultdict(dict)
    for row in rows:
        if row["status"] == "ok":
            grouped[(str(row["input_variant"]), str(row["id"]))][str(row["decoding"])] = row
    result: dict[str, dict[str, dict[str, list[dict[str, object]]]]] = {}
    for input_variant in ("plain", "diacritized"):
        result[input_variant] = {}
        for beam_name in ("beam_2", "beam_4"):
            cases = {"corrects_normalized_mismatch": [], "introduces_normalized_mismatch": []}
            for (variant, _identifier), predictions in grouped.items():
                if variant != input_variant or beam_name not in predictions or "greedy" not in predictions:
                    continue
                greedy, beam = predictions["greedy"], predictions[beam_name]
                evidence = {
                    "id": greedy["id"],
                    "arabic": greedy["arabic"],
                    "reference_indonesian": greedy["reference_indonesian"],
                    "greedy_prediction": greedy["predicted_text"],
                    "beam_prediction": beam["predicted_text"],
                }
                if not bool(greedy["normalized_exact_match"]) and bool(beam["normalized_exact_match"]):
                    cases["corrects_normalized_mismatch"].append(evidence)
                if bool(greedy["normalized_exact_match"]) and not bool(beam["normalized_exact_match"]):
                    cases["introduces_normalized_mismatch"].append(evidence)
            result[input_variant][beam_name] = cases
    return result


def write_csv(rows: list[dict[str, object]], path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=list(rows[0]) if rows else [])
        writer.writeheader()
        writer.writerows(rows)


def write_report(
    path: Path,
    startup_sec: float,
    summaries: list[dict[str, object]],
    analysis: dict[str, dict[str, int]],
    change_cases: dict[str, dict[str, dict[str, list[dict[str, object]]]]],
) -> None:
    lines = [
        "# NLLB-200 Decoding Experiment",
        "",
        "All six configurations were run in one local CPU process after one excluded warmup call. Production API decoding was not changed.",
        "",
        f"- Model startup time: {startup_sec:.4f} s",
        "- Model: `facebook/nllb-200-distilled-600M`",
        "- Direction: `arb_Arab` -> `ind_Latn`; target token is tokenizer-derived; `max_new_tokens=32`; deterministic batch size 1.",
        "- Raw and normalized exact match are not semantic accuracy. Semantic fields are `needs_review` unless a human review is recorded.",
        "",
        "## Configuration metrics",
        "",
        "| Input | Decoding | Raw EM | Normalized EM | Avg latency | Median | P95 | Max | Semantic coverage | Semantic accuracy |",
        "|---|---|---:|---:|---:|---:|---:|---:|---:|---:|",
    ]
    for row in summaries:
        semantic = "not available" if row["human_validated_semantic_accuracy"] is None else f"{row['human_validated_semantic_accuracy']:.2%}"
        lines.append(
            f"| {row['input_variant']} | {row['decoding']} | {row['raw_exact_match_accuracy']:.2%} | "
            f"{row['normalized_exact_match_accuracy']:.2%} | {row['average_latency_sec']:.4f} s | "
            f"{row['median_latency_sec']:.4f} s | {row['p95_latency_sec']:.4f} s | {row['maximum_latency_sec']:.4f} s | "
            f"{row['semantic_review_coverage']:.2%} | {semantic} |"
        )
    lines.extend(["", "## Prediction-change analysis", ""])
    for variant, counts in analysis.items():
        lines.append(f"### {variant}")
        lines.append("")
        for label, value in counts.items():
            lines.append(f"- {label.replace('_', ' ')}: {value}")
        lines.append("")
        for beam_name, cases in change_cases[variant].items():
            for kind, examples in cases.items():
                if not examples:
                    continue
                lines.append(f"{beam_name} {kind.replace('_', ' ')} (normalized-match signal only):")
                lines.append("")
                for example in examples:
                    lines.append(
                        f"- `{example['arabic']}`: greedy `{example['greedy_prediction']}` -> "
                        f"{beam_name} `{example['beam_prediction']}` (reference: `{example['reference_indonesian']}`)"
                    )
                lines.append("")
    lines.extend(
        [
            "## Recommendation",
            "",
            "Select a production decoding change only after human semantic review of the prediction CSV. A normalized-match change alone is insufficient evidence, and any beam latency increase must be justified by reviewed improvements.",
            "",
        ]
    )
    path.write_text("\n".join(lines), encoding="utf-8")


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Run six controlled local NLLB decoding configurations.")
    parser.add_argument("--dataset", type=Path, default=MODULE_DIR / "data" / "vocabulary_50.csv")
    parser.add_argument("--model-path", type=Path, default=DEFAULT_MODEL_PATH)
    parser.add_argument("--output-dir", type=Path, default=MODULE_DIR / "results")
    parser.add_argument("--max-new-tokens", type=int, default=32)
    parser.add_argument("--confirm-live-run", action="store_true", help="Required before loading the real model.")
    args = parser.parse_args(argv)
    if args.max_new_tokens < 1 or args.max_new_tokens > 256:
        parser.error("--max-new-tokens must be between 1 and 256.")
    if not args.confirm_live_run:
        parser.error("Refusing model inference without --confirm-live-run.")
    return args


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    samples = load_vocabulary(args.dataset)
    runner = LocalExperimentRunner(args.model_path)
    rows, startup_sec = run_experiment(runner, samples, max_new_tokens=args.max_new_tokens)
    summaries = summarize_configuration(rows)
    analysis = analyze_changes(rows)
    write_csv(rows, args.output_dir / "decoding_predictions.csv")
    write_csv(summaries, args.output_dir / "decoding_comparison.csv")
    write_report(args.output_dir / "decoding_report.md", startup_sec, summaries, analysis, collect_change_cases(rows))
    print(json.dumps({"startup_sec": startup_sec, "configurations": summaries, "prediction_changes": analysis}, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
