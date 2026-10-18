"""Controlled context diagnostic for ambiguous Arabic vocabulary; never alters production inputs."""

from __future__ import annotations

import argparse
import csv
import json
import statistics
import time
from dataclasses import dataclass
from pathlib import Path

try:
    from .dataset import load_vocabulary
    from .local_experiment import LocalExperimentRunner
    from .metrics import likely_non_indonesian, normalize_formatting, normalized_exact_match, raw_exact_match
except ImportError:  # pragma: no cover - documented direct CLI path.
    from dataset import load_vocabulary
    from local_experiment import LocalExperimentRunner
    from metrics import likely_non_indonesian, normalize_formatting, normalized_exact_match, raw_exact_match


MODULE_DIR = Path(__file__).resolve().parent
DEFAULT_MODEL_PATH = MODULE_DIR.parent / "models" / "nllb-200-distilled-600M"
REQUIRED_COLUMNS = {
    "case_id", "source_id", "category", "standalone_plain", "standalone_diacritized", "standalone_references",
    "context_plain", "context_diacritized", "context_references", "notes",
}


@dataclass(frozen=True)
class ContextCase:
    case_id: str
    source_id: str
    category: str
    standalone_plain: str
    standalone_diacritized: str
    standalone_references: tuple[str, ...]
    context_plain: str
    context_diacritized: str
    context_references: tuple[str, ...]
    notes: str


def _references(value: str) -> tuple[str, ...]:
    result = tuple(part.strip() for part in value.split("|") if part.strip())
    if not result:
        raise ValueError("Context references must not be empty.")
    return result


def load_context_cases(path: Path, vocabulary_path: Path) -> list[ContextCase]:
    """Validate context cases against the source IDs of the 50-sample dataset."""
    vocabulary_ids = {sample.identifier for sample in load_vocabulary(vocabulary_path)}
    with path.open("r", encoding="utf-8", newline="") as handle:
        reader = csv.DictReader(handle)
        if reader.fieldnames is None or not REQUIRED_COLUMNS.issubset(reader.fieldnames):
            raise ValueError("Context dataset is missing required columns.")
        rows = list(reader)
    cases: list[ContextCase] = []
    seen: set[str] = set()
    for number, row in enumerate(rows, start=2):
        case_id = (row.get("case_id") or "").strip()
        source_id = (row.get("source_id") or "").strip()
        texts = [
            row.get("standalone_plain") or "", row.get("standalone_diacritized") or "",
            row.get("context_plain") or "", row.get("context_diacritized") or "",
        ]
        if not case_id or case_id in seen or source_id not in vocabulary_ids or not all(text.strip() for text in texts):
            raise ValueError(f"Invalid context case at CSV row {number}.")
        seen.add(case_id)
        cases.append(
            ContextCase(
                case_id=case_id,
                source_id=source_id,
                category=(row.get("category") or "").strip(),
                standalone_plain=(row.get("standalone_plain") or "").strip(),
                standalone_diacritized=(row.get("standalone_diacritized") or "").strip(),
                standalone_references=_references(row.get("standalone_references") or ""),
                context_plain=(row.get("context_plain") or "").strip(),
                context_diacritized=(row.get("context_diacritized") or "").strip(),
                context_references=_references(row.get("context_references") or ""),
                notes=(row.get("notes") or "").strip(),
            )
        )
    if not cases:
        raise ValueError("Context dataset is empty.")
    return cases


def _input(case: ContextCase, input_variant: str, form: str) -> tuple[str, tuple[str, ...]]:
    if form == "standalone":
        return (
            case.standalone_diacritized if input_variant == "diacritized" else case.standalone_plain,
            case.standalone_references,
        )
    return (
        case.context_diacritized if input_variant == "diacritized" else case.context_plain,
        case.context_references,
    )


def run_experiment(runner: LocalExperimentRunner, cases: list[ContextCase], *, max_new_tokens: int) -> tuple[list[dict[str, object]], float]:
    started = time.perf_counter()
    runner.load()
    startup_sec = round(time.perf_counter() - started, 4)
    runner.translate(cases[0].standalone_plain, num_beams=1, max_new_tokens=max_new_tokens)  # excluded warmup
    rows: list[dict[str, object]] = []
    for case in cases:
        for input_variant in ("plain", "diacritized"):
            for form in ("standalone", "context"):
                source, references = _input(case, input_variant, form)
                request_started = time.perf_counter()
                try:
                    predicted = runner.translate(source, num_beams=1, max_new_tokens=max_new_tokens)
                    latency = round(time.perf_counter() - request_started, 4)
                    rows.append(
                        {
                            "case_id": case.case_id, "source_id": case.source_id, "category": case.category,
                            "input_variant": input_variant, "form": form, "num_beams": 1, "arabic": source,
                            "reference_indonesian": "|".join(references), "predicted_text": predicted,
                            "normalized_prediction": normalize_formatting(predicted),
                            "raw_exact_match": raw_exact_match(predicted, references),
                            "normalized_exact_match": normalized_exact_match(predicted, references),
                            "likely_non_indonesian": likely_non_indonesian(predicted),
                            "semantic_review": "needs_review", "review_notes": "", "latency_sec": latency,
                            "latency_type": "internal_inference_warm", "status": "ok", "error": "", "notes": case.notes,
                        }
                    )
                except Exception as error:
                    rows.append(
                        {
                            "case_id": case.case_id, "source_id": case.source_id, "category": case.category,
                            "input_variant": input_variant, "form": form, "num_beams": 1, "arabic": source,
                            "reference_indonesian": "|".join(references), "predicted_text": "", "normalized_prediction": "",
                            "raw_exact_match": False, "normalized_exact_match": False, "likely_non_indonesian": False,
                            "semantic_review": "needs_review", "review_notes": "", "latency_sec": "",
                            "latency_type": "internal_inference_warm", "status": "failed", "error": f"{type(error).__name__}: {error}", "notes": case.notes,
                        }
                    )
    return rows, startup_sec


def build_comparison(rows: list[dict[str, object]]) -> list[dict[str, object]]:
    indexed = {(str(row["case_id"]), str(row["input_variant"]), str(row["form"])): row for row in rows}
    comparisons: list[dict[str, object]] = []
    for case_id, input_variant, _form in sorted(indexed):
        if _form != "standalone":
            continue
        standalone = indexed[(case_id, input_variant, "standalone")]
        context = indexed[(case_id, input_variant, "context")]
        standalone_match, context_match = bool(standalone["normalized_exact_match"]), bool(context["normalized_exact_match"])
        if not standalone_match and context_match:
            signal = "context_changes_to_normalized_match"
        elif standalone_match and not context_match:
            signal = "context_loses_normalized_match"
        elif standalone_match:
            signal = "both_normalized_match"
        else:
            signal = "both_normalized_mismatch"
        comparisons.append(
            {
                "case_id": case_id, "source_id": standalone["source_id"], "category": standalone["category"],
                "input_variant": input_variant, "standalone_arabic": standalone["arabic"],
                "standalone_reference": standalone["reference_indonesian"], "standalone_prediction": standalone["predicted_text"],
                "standalone_normalized_exact_match": standalone_match, "standalone_latency_sec": standalone["latency_sec"],
                "standalone_semantic_review": "needs_review", "context_arabic": context["arabic"],
                "context_reference": context["reference_indonesian"], "context_prediction": context["predicted_text"],
                "context_normalized_exact_match": context_match, "context_latency_sec": context["latency_sec"],
                "context_semantic_review": "needs_review", "normalized_match_signal": signal,
                "semantic_conclusion": "needs_review", "notes": standalone["notes"],
            }
        )
    return comparisons


def summarize(rows: list[dict[str, object]]) -> list[dict[str, object]]:
    summaries: list[dict[str, object]] = []
    for input_variant in ("plain", "diacritized"):
        for form in ("standalone", "context"):
            group = [row for row in rows if row["input_variant"] == input_variant and row["form"] == form]
            successful = [row for row in group if row["status"] == "ok"]
            latencies = [float(row["latency_sec"]) for row in successful]
            summaries.append(
                {
                    "input_variant": input_variant, "form": form, "total_samples": len(group), "successful_translations": len(successful),
                    "normalized_exact_matches": sum(bool(row["normalized_exact_match"]) for row in successful),
                    "normalized_exact_match_accuracy": sum(bool(row["normalized_exact_match"]) for row in successful) / len(successful) if successful else 0.0,
                    "average_latency_sec": round(statistics.mean(latencies), 4) if latencies else None,
                    "semantic_review_coverage": 0.0, "human_validated_semantic_accuracy": None,
                }
            )
    return summaries


def write_csv(rows: list[dict[str, object]], path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=list(rows[0]))
        writer.writeheader()
        writer.writerows(rows)


def write_report(path: Path, startup_sec: float, summaries: list[dict[str, object]], comparisons: list[dict[str, object]]) -> None:
    lines = [
        "# NLLB-200 Context Sensitivity Experiment", "",
        "This is a diagnostic experiment. Context was supplied only to test natural phrases and is not production input preprocessing.", "",
        f"- Model startup: {startup_sec:.4f} s", "- Greedy decoding: `num_beams=1`, `max_new_tokens=32`, CPU, one persistent experiment model.",
        "- Exact-match signals use separate references for standalone words and contextual phrases. They are not semantic conclusions.", "",
        "## Metrics", "", "| Input | Form | Normalized EM | Avg internal latency | Semantic coverage |", "|---|---|---:|---:|---:|",
    ]
    for row in summaries:
        lines.append(f"| {row['input_variant']} | {row['form']} | {row['normalized_exact_match_accuracy']:.2%} | {row['average_latency_sec']:.4f} s | 0.00% |")
    lines.extend(["", "## Paired context signals", ""])
    for row in comparisons:
        lines.append(
            f"- `{row['standalone_arabic']}` -> `{row['standalone_prediction']}`; context `{row['context_arabic']}` -> `{row['context_prediction']}`: `{row['normalized_match_signal']}`. Semantic conclusion: `needs_review`."
        )
    lines.extend(["", "## Recommendation", "", "Do not prepend any diagnostic phrase to OCR output. If context improves a case, it only motivates future human-reviewed UX or document-level context research; the production translator must keep the original OCR text.", ""])
    path.write_text("\n".join(lines), encoding="utf-8")


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Run a local CPU context sensitivity diagnostic.")
    parser.add_argument("--dataset", type=Path, default=MODULE_DIR / "data" / "vocabulary_50.csv")
    parser.add_argument("--context-dataset", type=Path, default=MODULE_DIR / "data" / "context_cases_v2.csv")
    parser.add_argument("--model-path", type=Path, default=DEFAULT_MODEL_PATH)
    parser.add_argument("--output-dir", type=Path, default=MODULE_DIR / "results")
    parser.add_argument("--max-new-tokens", type=int, default=32)
    parser.add_argument("--confirm-live-run", action="store_true")
    args = parser.parse_args(argv)
    if not args.confirm_live_run:
        parser.error("Refusing model inference without --confirm-live-run.")
    if not 1 <= args.max_new_tokens <= 256:
        parser.error("--max-new-tokens must be between 1 and 256.")
    return args


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    cases = load_context_cases(args.context_dataset, args.dataset)
    rows, startup_sec = run_experiment(LocalExperimentRunner(args.model_path), cases, max_new_tokens=args.max_new_tokens)
    comparisons, summaries = build_comparison(rows), summarize(rows)
    write_csv(rows, args.output_dir / "context_predictions.csv")
    write_csv(comparisons, args.output_dir / "context_comparison.csv")
    write_report(args.output_dir / "context_report.md", startup_sec, summaries, comparisons)
    print(json.dumps({"startup_sec": startup_sec, "metrics": summaries, "comparison_count": len(comparisons)}, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
