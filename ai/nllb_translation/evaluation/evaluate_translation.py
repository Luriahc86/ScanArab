"""Run an opt-in HTTP evaluation against an already-running NLLB API."""

from __future__ import annotations

import argparse
import csv
import json
import statistics
import sys
import time
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen

try:  # Supports both `python evaluation/evaluate_translation.py` and package imports in pytest.
    from .dataset import VocabularySample, load_vocabulary
    from .metrics import (
        likely_non_indonesian,
        normalize_formatting,
        normalized_exact_match,
        raw_exact_match,
        summarize_exact_matches,
    )
except ImportError:  # pragma: no cover - exercised by the documented CLI path.
    from dataset import VocabularySample, load_vocabulary
    from metrics import likely_non_indonesian, normalize_formatting, normalized_exact_match, raw_exact_match, summarize_exact_matches


MODULE_DIR = Path(__file__).resolve().parent
DEFAULT_DATASET = MODULE_DIR / "data" / "vocabulary_50.csv"
DEFAULT_RESULTS = MODULE_DIR / "results" / "baseline_results.csv"


def request_translation(endpoint: str, text: str, timeout_sec: float) -> tuple[str, float]:
    body = json.dumps({"text": text, "src_lang": "arb_Arab", "tgt_lang": "ind_Latn"}).encode("utf-8")
    request = Request(endpoint, data=body, headers={"Content-Type": "application/json"}, method="POST")
    started = time.perf_counter()
    with urlopen(request, timeout=timeout_sec) as response:  # nosec B310 - endpoint is explicit CLI input.
        payload = json.loads(response.read().decode("utf-8"))
    latency = round(time.perf_counter() - started, 4)
    translated = payload.get("translated_text")
    if not isinstance(translated, str):
        raise ValueError("API response does not contain translated_text.")
    return translated, latency


def evaluate(
    samples: list[VocabularySample],
    *,
    endpoint: str,
    input_form: str,
    timeout_sec: float,
) -> list[dict[str, object]]:
    rows: list[dict[str, object]] = []
    for sample in samples:
        source = sample.arabic_diacritized if input_form == "diacritized" else sample.arabic
        row: dict[str, object] = {
            "id": sample.identifier,
            "input_variant": input_form,
            "arabic": source,
            "reference_indonesian": "|".join(sample.reference_indonesian),
            "category": sample.category,
            "reference_status": sample.reference_status,
            "predicted_text": "",
            "normalized_prediction": "",
            "raw_exact_match": False,
            "normalized_exact_match": False,
            "exact_match": False,
            "likely_non_indonesian": False,
            "semantic_review": "needs_review",
            "review_notes": "",
            "latency_sec": "",
            "latency_type": "http_end_to_end",
            "status": "failed",
            "error": "",
        }
        try:
            prediction, latency = request_translation(endpoint, source, timeout_sec)
            row.update(
                {
                    "predicted_text": prediction,
                    "normalized_prediction": normalize_formatting(prediction),
                    "raw_exact_match": raw_exact_match(prediction, sample.reference_indonesian),
                    "normalized_exact_match": normalized_exact_match(prediction, sample.reference_indonesian),
                    # Retained only for consumers of the earlier evaluator output.
                    "exact_match": normalized_exact_match(prediction, sample.reference_indonesian),
                    "likely_non_indonesian": likely_non_indonesian(prediction),
                    "latency_sec": latency,
                    "status": "ok",
                }
            )
        except (HTTPError, URLError, TimeoutError, ValueError) as error:
            row["error"] = f"{type(error).__name__}: {error}"
        rows.append(row)
    return rows


def write_results(rows: list[dict[str, object]], path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=list(rows[0]) if rows else [])
        writer.writeheader()
        writer.writerows(rows)


def build_summary(rows: list[dict[str, object]], *, input_form: str, endpoint: str) -> dict[str, object]:
    summary: dict[str, object] = {
        "experiment": "baseline_http_evaluation",
        "input_form": input_form,
        "endpoint": endpoint,
        "raw_metric": "Literal prediction/reference comparison; no case, whitespace, or punctuation normalization.",
        "normalized_metric": "Unicode NFC; casefold; collapsed/trimmed whitespace; spaces before punctuation removed; terminal punctuation removed; semantic meaning not changed.",
        **summarize_exact_matches(rows),
    }
    latencies = [float(row["latency_sec"]) for row in rows if row["status"] == "ok"]
    if latencies:
        summary["latency_sec"] = {
            "average": round(statistics.mean(latencies), 4),
            "median": round(statistics.median(latencies), 4),
            "minimum": round(min(latencies), 4),
            "maximum": round(max(latencies), 4),
        }
    return summary


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Evaluate 50 manually curated words through the running NLLB API.")
    parser.add_argument("--dataset", type=Path, default=DEFAULT_DATASET)
    parser.add_argument("--endpoint", default="http://127.0.0.1:8002/translate")
    parser.add_argument("--output", type=Path, default=DEFAULT_RESULTS)
    parser.add_argument("--summary-output", type=Path)
    parser.add_argument("--input-form", choices=("plain", "diacritized"), default="plain")
    parser.add_argument("--timeout-sec", type=float, default=120.0)
    parser.add_argument("--limit", type=int, default=50)
    parser.add_argument("--confirm-live-run", action="store_true", help="Required before any HTTP inference request.")
    args = parser.parse_args(argv)
    if args.timeout_sec <= 0 or args.limit < 1:
        parser.error("--timeout-sec and --limit must be positive.")
    if not args.confirm_live_run:
        parser.error("Refusing live inference without --confirm-live-run.")
    return args


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    samples = load_vocabulary(args.dataset)[: args.limit]
    rows = evaluate(samples, endpoint=args.endpoint, input_form=args.input_form, timeout_sec=args.timeout_sec)
    write_results(rows, args.output)
    summary = build_summary(rows, input_form=args.input_form, endpoint=args.endpoint)
    summary_path = args.summary_output or args.output.with_suffix(".summary.json")
    summary_path.parent.mkdir(parents=True, exist_ok=True)
    summary_path.write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    return 0 if summary["failed_rows"] == 0 else 2


if __name__ == "__main__":
    raise SystemExit(main())
