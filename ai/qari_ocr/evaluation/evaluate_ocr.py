"""Run a deliberate live QARI-OCR evaluation against prepared ground truth."""

from __future__ import annotations

import argparse
import csv
import json
import platform
import statistics
import subprocess
from datetime import UTC, datetime
from pathlib import Path
from typing import Any

import requests

try:
    from .metrics import character_error_rate, normalize_text, word_error_rate
    from .paths import GENERAL_BASELINE_ROOT
except ImportError:  # Enables: python evaluation/evaluate_ocr.py
    from metrics import character_error_rate, normalize_text, word_error_rate
    from paths import GENERAL_BASELINE_ROOT


DEFAULT_ENDPOINT = "http://127.0.0.1:8001/recognize"
PREDICTION_FIELDS = [
    "filename", "ground_truth", "predicted_word", "confidence", "cer", "wer",
    "exact_match", "latency_sec", "status",
]


def _hardware_info() -> dict[str, Any]:
    info: dict[str, Any] = {
        "platform": platform.platform(),
        "python": platform.python_version(),
    }
    try:
        result = subprocess.run(
            ["nvidia-smi", "--query-gpu=name,memory.total,driver_version", "--format=csv,noheader"],
            capture_output=True,
            check=True,
            text=True,
            timeout=10,
        )
        info["gpus"] = [line.strip() for line in result.stdout.splitlines() if line.strip()]
    except (FileNotFoundError, subprocess.SubprocessError):
        info["gpus"] = []
    return info


def _read_ground_truth(ground_truth_path: Path, images_directory: Path) -> list[dict[str, str]]:
    if not ground_truth_path.is_file():
        raise FileNotFoundError(f"Ground truth file was not found: {ground_truth_path}")
    with ground_truth_path.open(newline="", encoding="utf-8") as source:
        rows = list(csv.DictReader(source))
    expected = {"filename", "ground_truth", "original_path"}
    if not rows or not expected.issubset(rows[0]):
        raise ValueError("ground_truth.csv must contain filename, ground_truth, and original_path columns.")
    for row in rows:
        if not row["ground_truth"] or not (images_directory / row["filename"]).is_file():
            raise ValueError(f"Prepared input is incomplete for {row.get('filename', '<unknown>')}.")
    return rows


def _failure_row(row: dict[str, str], status: str) -> dict[str, Any]:
    return {
        "filename": row["filename"],
        "ground_truth": row["ground_truth"],
        "predicted_word": None,
        "confidence": None,
        "cer": None,
        "wer": None,
        "exact_match": None,
        "latency_sec": None,
        "status": status,
    }


def _evaluate_rows(
    rows: list[dict[str, str]],
    images_directory: Path,
    endpoint: str,
    timeout_seconds: float,
) -> list[dict[str, Any]]:
    """Issue exactly one request per supplied image; failed calls stay unscored."""
    predictions: list[dict[str, Any]] = []
    with requests.Session() as session:
        for row in rows:
            image_path = images_directory / row["filename"]
            try:
                with image_path.open("rb") as image:
                    response = session.post(
                        endpoint,
                        files={"image": (image_path.name, image, "image/jpeg")},
                        timeout=timeout_seconds,
                    )
            except requests.Timeout:
                predictions.append(_failure_row(row, "http_timeout"))
                continue
            except requests.RequestException:
                predictions.append(_failure_row(row, "http_error"))
                continue
            if response.status_code != 200:
                predictions.append(_failure_row(row, f"http_{response.status_code}"))
                continue
            try:
                raw = response.json()
                predicted_word = raw["word"]
                confidence = float(raw["confidence"])
                latency_sec = float(raw["latency_sec"])
                if not isinstance(predicted_word, str) or not 0.0 <= confidence <= 1.0 or latency_sec < 0:
                    raise ValueError("Invalid response fields")
            except (ValueError, KeyError, TypeError):
                predictions.append(_failure_row(row, "invalid_response"))
                continue

            character_distance, character_count, cer = character_error_rate(row["ground_truth"], predicted_word)
            word_distance, word_count, wer = word_error_rate(row["ground_truth"], predicted_word)
            predictions.append({
                "filename": row["filename"],
                "ground_truth": row["ground_truth"],
                "predicted_word": predicted_word,
                "confidence": confidence,
                "cer": cer,
                "wer": wer,
                "exact_match": normalize_text(row["ground_truth"]) == normalize_text(predicted_word),
                "latency_sec": latency_sec,
                "status": "ok",
                "_character_distance": character_distance,
                "_character_count": character_count,
                "_word_distance": word_distance,
                "_word_count": word_count,
            })
    return predictions


def evaluate(
    ground_truth_path: Path,
    images_directory: Path,
    endpoint: str,
    timeout_seconds: float,
) -> list[dict[str, Any]]:
    """Issue exactly one request per prepared image; failed calls stay unscored."""
    return _evaluate_rows(_read_ground_truth(ground_truth_path, images_directory), images_directory, endpoint, timeout_seconds)


def _load_saved_predictions(predictions_path: Path) -> dict[str, dict[str, Any]]:
    if not predictions_path.is_file():
        raise FileNotFoundError(f"Previous predictions file was not found: {predictions_path}")
    with predictions_path.open(newline="", encoding="utf-8") as source:
        saved_rows = list(csv.DictReader(source))
    if not saved_rows or not set(PREDICTION_FIELDS).issubset(saved_rows[0]):
        raise ValueError("Previous predictions.csv has an unexpected format.")

    loaded: dict[str, dict[str, Any]] = {}
    for row in saved_rows:
        filename = row["filename"]
        if not filename or filename in loaded:
            raise ValueError("Previous predictions.csv must contain one unique row per filename.")
        if row["status"] == "ok":
            predicted_word = row["predicted_word"]
            character_distance, character_count, cer = character_error_rate(row["ground_truth"], predicted_word)
            word_distance, word_count, wer = word_error_rate(row["ground_truth"], predicted_word)
            loaded[filename] = {
                "filename": filename,
                "ground_truth": row["ground_truth"],
                "predicted_word": predicted_word,
                "confidence": float(row["confidence"]),
                "cer": cer,
                "wer": wer,
                "exact_match": normalize_text(row["ground_truth"]) == normalize_text(predicted_word),
                "latency_sec": float(row["latency_sec"]),
                "status": "ok",
                "_character_distance": character_distance,
                "_character_count": character_count,
                "_word_distance": word_distance,
                "_word_count": word_count,
            }
        else:
            loaded[filename] = _failure_row(row, row["status"])
    return loaded


def retry_failed(
    ground_truth_path: Path,
    images_directory: Path,
    previous_predictions_path: Path,
    endpoint: str,
    timeout_seconds: float,
) -> list[dict[str, Any]]:
    """Retry only failed rows, preserving previous successful predictions unchanged."""
    ground_truth_rows = _read_ground_truth(ground_truth_path, images_directory)
    previous = _load_saved_predictions(previous_predictions_path)
    expected_filenames = [row["filename"] for row in ground_truth_rows]
    if set(previous) != set(expected_filenames):
        raise ValueError("Previous predictions.csv does not match the prepared ground truth filenames.")

    failed_rows = [row for row in ground_truth_rows if previous[row["filename"]]["status"] != "ok"]
    if not failed_rows:
        return [previous[filename] for filename in expected_filenames]
    retried = {row["filename"]: row for row in _evaluate_rows(failed_rows, images_directory, endpoint, timeout_seconds)}
    return [retried.get(filename, previous[filename]) for filename in expected_filenames]


def build_summary(predictions: list[dict[str, Any]], endpoint: str) -> dict[str, Any]:
    successful = [row for row in predictions if row["status"] == "ok"]
    character_distance = sum(row["_character_distance"] for row in successful)
    character_count = sum(row["_character_count"] for row in successful)
    word_distance = sum(row["_word_distance"] for row in successful)
    word_count = sum(row["_word_count"] for row in successful)
    latencies = [row["latency_sec"] for row in successful]
    return {
        "total_samples": len(predictions),
        "successful_requests": len(successful),
        "failed_requests": len(predictions) - len(successful),
        "corpus_cer": character_distance / character_count if character_count else None,
        "corpus_wer": word_distance / word_count if word_count else None,
        "exact_match_accuracy": sum(row["exact_match"] for row in successful) / len(successful) if successful else None,
        "average_latency_sec": statistics.mean(latencies) if latencies else None,
        "median_latency_sec": statistics.median(latencies) if latencies else None,
        "endpoint": endpoint,
        "normalization": "Unicode NFC; all whitespace collapsed to one space; leading/trailing whitespace removed; no letters, diacritics, tatweel, or punctuation removed.",
        "hardware_info": _hardware_info(),
        "created_at_utc": datetime.now(UTC).isoformat(),
    }


def _write_outputs(results_directory: Path, predictions: list[dict[str, Any]], summary: dict[str, Any]) -> None:
    results_directory.mkdir(parents=True, exist_ok=True)
    with (results_directory / "predictions.csv").open("w", newline="", encoding="utf-8") as output:
        writer = csv.DictWriter(output, fieldnames=PREDICTION_FIELDS)
        writer.writeheader()
        for row in predictions:
            writer.writerow({field: row.get(field) for field in PREDICTION_FIELDS})
    (results_directory / "summary.json").write_text(
        json.dumps(summary, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    report = "\n".join([
        "# QARI-OCR Evaluation Report",
        "",
        f"- Endpoint: `{summary['endpoint']}`",
        f"- Total samples: {summary['total_samples']}",
        f"- Successful requests: {summary['successful_requests']}",
        f"- Failed requests: {summary['failed_requests']}",
        f"- Corpus CER: {summary['corpus_cer']}",
        f"- Corpus WER: {summary['corpus_wer']}",
        f"- Exact-match accuracy: {summary['exact_match_accuracy']}",
        f"- Average latency (s): {summary['average_latency_sec']}",
        f"- Median latency (s): {summary['median_latency_sec']}",
        "",
        "## Normalization",
        "",
        summary["normalization"],
        "",
        "Failed HTTP/inference requests are not assigned a prediction and are excluded from CER, WER, exact-match, and latency aggregates.",
    ]) + "\n"
    (results_directory / "evaluation_report.md").write_text(report, encoding="utf-8")


def main() -> int:
    parser = argparse.ArgumentParser(description="Evaluate prepared images against a running QARI-OCR API.")
    parser.add_argument("--ground-truth", type=Path, default=GENERAL_BASELINE_ROOT / "data" / "ground_truth.csv")
    parser.add_argument("--images-dir", type=Path, default=GENERAL_BASELINE_ROOT / "data" / "images")
    parser.add_argument("--results-dir", type=Path, default=GENERAL_BASELINE_ROOT / "results")
    parser.add_argument("--endpoint", default=DEFAULT_ENDPOINT)
    parser.add_argument("--timeout-seconds", type=float, default=300.0)
    parser.add_argument(
        "--retry-failed-from",
        type=Path,
        help="Retry only non-ok rows from this predictions.csv and preserve prior successful rows.",
    )
    parser.add_argument("--confirm-live-run", action="store_true", help="Required: sends requests to the running OCR service.")
    args = parser.parse_args()
    if not args.confirm_live_run:
        parser.error("Refusing to send OCR requests without --confirm-live-run.")
    if args.retry_failed_from:
        predictions = retry_failed(
            args.ground_truth,
            args.images_dir,
            args.retry_failed_from,
            args.endpoint,
            args.timeout_seconds,
        )
    else:
        predictions = evaluate(args.ground_truth, args.images_dir, args.endpoint, args.timeout_seconds)
    summary = build_summary(predictions, args.endpoint)
    _write_outputs(args.results_dir, predictions, summary)
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
