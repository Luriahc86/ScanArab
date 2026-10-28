"""Paired live comparison: translate QARI word_raw and harakat from the same image."""

from __future__ import annotations

import argparse
import csv
from collections import Counter
import json
import mimetypes
import re
import statistics
import time
import unicodedata
import uuid
from datetime import datetime, timezone
from pathlib import Path
from urllib.error import HTTPError, URLError
from urllib.request import Request, urlopen


SCRIPT_DIR = Path(__file__).resolve().parent
REPO_ROOT = SCRIPT_DIR.parents[2]
DEFAULT_DATA = REPO_ROOT / "ai" / "qari_ocr" / "evaluation" / "artifacts" / "paired_diacritics_50" / "data"
DEFAULT_RESULTS = DEFAULT_DATA.parent / "results"
FIELDS = [
    "filename", "ground_truth_arabic", "original_path",
    "qari_word_raw", "qari_harakat", "qari_harakat_status", "ocr_confidence",
    "ocr_http_latency_sec", "ocr_inference_latency_sec", "ocr_status", "ocr_error",
    "plain_translation", "plain_http_latency_sec", "plain_inference_latency_sec",
    "plain_translation_status", "plain_translation_error", "plain_semantic_review",
    "harakat_translation", "harakat_http_latency_sec", "harakat_inference_latency_sec",
    "harakat_translation_status", "harakat_translation_error", "harakat_semantic_review",
    "normalized_outputs_equal", "semantic_comparison", "review_notes",
]


def compare_normalize(value: str) -> str:
    """Normalize presentation for comparing paired outputs; this is not a quality metric."""
    value = unicodedata.normalize("NFC", value).casefold()
    value = re.sub(r"\s+", " ", value).strip()
    value = re.sub(r"\s+([,.;:!?])", r"\1", value)
    return re.sub(r"[.!?]+$", "", value).strip()


def _read_json_response(request: Request, timeout_sec: float) -> tuple[dict, float]:
    started = time.perf_counter()
    with urlopen(request, timeout=timeout_sec) as response:  # nosec B310 - endpoints are explicit CLI inputs.
        payload = json.loads(response.read().decode("utf-8"))
    if not isinstance(payload, dict):
        raise ValueError("Service response must be a JSON object.")
    return payload, round(time.perf_counter() - started, 4)


def request_ocr(endpoint: str, image_path: Path, timeout_sec: float) -> tuple[dict, float]:
    boundary = f"----ScanArab{uuid.uuid4().hex}"
    mime = mimetypes.guess_type(image_path.name)[0] or "application/octet-stream"
    content = image_path.read_bytes()
    body = b"\r\n".join([
        f"--{boundary}".encode(),
        f'Content-Disposition: form-data; name="image"; filename="{image_path.name}"'.encode(),
        f"Content-Type: {mime}".encode(),
        b"", content,
        f"--{boundary}--".encode(), b"",
    ])
    request = Request(
        endpoint,
        data=body,
        headers={"Content-Type": f"multipart/form-data; boundary={boundary}"},
        method="POST",
    )
    payload, latency = _read_json_response(request, timeout_sec)
    if not isinstance(payload.get("word"), str) or not isinstance(payload.get("harakat"), str):
        raise ValueError("QARI response must contain string fields 'word' and 'harakat'.")
    return payload, latency


def request_translation(endpoint: str, text: str, timeout_sec: float) -> tuple[str, float, float | str]:
    body = json.dumps({"text": text, "src_lang": "arb_Arab", "tgt_lang": "ind_Latn"}).encode("utf-8")
    request = Request(endpoint, data=body, headers={"Content-Type": "application/json"}, method="POST")
    payload, http_latency = _read_json_response(request, timeout_sec)
    translated = payload.get("translated_text")
    if not isinstance(translated, str):
        raise ValueError("NLLB response does not contain string field 'translated_text'.")
    inference_latency = payload.get("latency_sec", "")
    if inference_latency != "":
        inference_latency = float(inference_latency)
    return translated, http_latency, inference_latency


def _error_text(error: Exception) -> str:
    if isinstance(error, HTTPError):
        try:
            detail = error.read().decode("utf-8", errors="replace")[:300]
        except OSError:
            detail = ""
        return f"HTTPError {error.code}: {detail}"
    return f"{type(error).__name__}: {error}"


def _write_csv(path: Path, rows: list[dict[str, object]]) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="") as handle:
        writer = csv.DictWriter(handle, fieldnames=FIELDS)
        writer.writeheader()
        writer.writerows(rows)


def _latency_summary(rows: list[dict[str, object]], field: str) -> dict[str, float | None]:
    values = sorted(float(row[field]) for row in rows if row[field] not in ("", None))
    if not values:
        return {"count": 0, "average_sec": None, "median_sec": None, "p95_sec": None}
    p95_index = max(0, min(len(values) - 1, int(0.95 * len(values) + 0.999999) - 1))
    return {
        "count": len(values),
        "average_sec": round(statistics.mean(values), 4),
        "median_sec": round(statistics.median(values), 4),
        "p95_sec": round(values[p95_index], 4),
    }


def run_experiment(
    ground_truth_csv: Path,
    images_dir: Path,
    results_dir: Path,
    qari_endpoint: str,
    nllb_endpoint: str,
    timeout_sec: float,
) -> dict[str, object]:
    with ground_truth_csv.open(encoding="utf-8-sig", newline="") as handle:
        reader = csv.DictReader(handle)
        required = {"filename", "ground_truth", "original_path"}
        if not required.issubset(reader.fieldnames or ()):
            raise ValueError(f"Ground-truth CSV must contain columns: {', '.join(sorted(required))}.")
        samples = list(reader)
    if len(samples) != 50:
        raise ValueError(f"Expected exactly 50 image samples, found {len(samples)}.")
    for sample in samples:
        if not sample["ground_truth"].strip():
            raise ValueError(f"Missing Arabic ground truth for {sample['filename']}.")
        if not (images_dir / sample["filename"]).is_file():
            raise FileNotFoundError(f"Image not found: {images_dir / sample['filename']}")

    results_dir.mkdir(parents=True, exist_ok=True)
    prediction_path = results_dir / "image_diacritics_predictions.csv"
    summary_path = results_dir / "image_diacritics_summary.json"
    report_path = results_dir / "image_diacritics_report.md"
    if any(path.exists() for path in (prediction_path, summary_path, report_path)):
        raise FileExistsError(f"Refusing to overwrite existing experiment output in {results_dir}.")

    rows: list[dict[str, object]] = []
    for index, sample in enumerate(samples, start=1):
        row: dict[str, object] = {
            "filename": sample["filename"],
            "ground_truth_arabic": sample["ground_truth"],
            "original_path": sample["original_path"],
            "qari_word_raw": "", "qari_harakat": "", "qari_harakat_status": "", "ocr_confidence": "",
            "ocr_http_latency_sec": "", "ocr_inference_latency_sec": "",
            "ocr_status": "failed", "ocr_error": "",
            "plain_translation": "", "plain_http_latency_sec": "", "plain_inference_latency_sec": "",
            "plain_translation_status": "not_run", "plain_translation_error": "",
            "plain_semantic_review": "needs_review",
            "harakat_translation": "", "harakat_http_latency_sec": "", "harakat_inference_latency_sec": "",
            "harakat_translation_status": "not_run", "harakat_translation_error": "",
            "harakat_semantic_review": "needs_review",
            "normalized_outputs_equal": "", "semantic_comparison": "needs_review", "review_notes": "",
        }
        try:
            image_path = images_dir / sample["filename"]
            qari, ocr_http_latency = request_ocr(qari_endpoint, image_path, timeout_sec)
            word_raw = qari["word"].strip()
            harakat = qari["harakat"].strip()
            row.update({
                "qari_word_raw": word_raw,
                "qari_harakat": harakat,
                "qari_harakat_status": qari.get("harakat_status", "unknown"),
                "ocr_confidence": qari.get("confidence", ""),
                "ocr_http_latency_sec": ocr_http_latency,
                "ocr_inference_latency_sec": qari.get("latency_sec", ""),
                "ocr_status": "ok",
            })
        except (HTTPError, URLError, TimeoutError, ValueError, OSError) as error:
            row["ocr_error"] = _error_text(error)
            rows.append(row)
            _write_csv(prediction_path, rows)
            print(f"[{index}/50] {sample['filename']}: OCR failed")
            continue

        for variant, source in (("plain", word_raw), ("harakat", harakat)):
            status_key = f"{variant}_translation_status"
            error_key = f"{variant}_translation_error"
            prediction_key = "plain_translation" if variant == "plain" else "harakat_translation"
            http_key = f"{variant}_http_latency_sec"
            inference_key = f"{variant}_inference_latency_sec"
            if not source:
                row[status_key] = "skipped_empty_ocr"
                continue
            try:
                prediction, http_latency, inference_latency = request_translation(
                    nllb_endpoint, source, timeout_sec
                )
                row.update({
                    prediction_key: prediction,
                    http_key: http_latency,
                    inference_key: inference_latency,
                    status_key: "ok",
                })
            except (HTTPError, URLError, TimeoutError, ValueError, OSError) as error:
                row[status_key] = "failed"
                row[error_key] = _error_text(error)

        if row["plain_translation_status"] == "ok" and row["harakat_translation_status"] == "ok":
            equal = compare_normalize(str(row["plain_translation"])) == compare_normalize(str(row["harakat_translation"]))
            row["normalized_outputs_equal"] = str(equal).lower()
            row["semantic_comparison"] = "needs_review"
        rows.append(row)
        _write_csv(prediction_path, rows)
        print(f"[{index}/50] {sample['filename']}: OCR ok; plain={row['plain_translation_status']}; harakat={row['harakat_translation_status']}")

    completed_pairs = [
        row for row in rows
        if row["plain_translation_status"] == "ok" and row["harakat_translation_status"] == "ok"
    ]
    same_count = sum(row["normalized_outputs_equal"] == "true" for row in completed_pairs)
    changed_count = len(completed_pairs) - same_count
    harakat_status_counts = Counter(
        str(row["qari_harakat_status"])
        for row in rows
        if row["ocr_status"] == "ok"
    )
    summary: dict[str, object] = {
        "experiment": "QARI image OCR plain versus harakat translation pair",
        "dataset_source": "medyas/arabic-ocr-printed-500k local archive; validation logical_gt",
        "sample_size": len(samples),
        "selection_seed": 42,
        "selection_scope": "1-3 logical_gt words",
        "qari_endpoint": qari_endpoint,
        "nllb_endpoint": nllb_endpoint,
        "nllb_model": "facebook/nllb-200-distilled-600M",
        "nllb_device": "cpu (service /ready verified before run)",
        "qari_successful": sum(row["ocr_status"] == "ok" for row in rows),
        "qari_failed": sum(row["ocr_status"] != "ok" for row in rows),
        "qari_word_harakat_different": sum(
            row["ocr_status"] == "ok" and row["qari_word_raw"] != row["qari_harakat"]
            for row in rows
        ),
        "qari_harakat_with_diacritic_marks": sum(
            row["ocr_status"] == "ok"
            and any(unicodedata.category(character).startswith("M") for character in str(row["qari_harakat"]))
            for row in rows
        ),
        "harakat_status_counts": dict(harakat_status_counts),
        "ocr_empty_text_outputs": sum(
            row["ocr_status"] == "ok" and not str(row["qari_word_raw"]).strip() and not str(row["qari_harakat"]).strip()
            for row in rows
        ),
        "plain_translation_successful": sum(row["plain_translation_status"] == "ok" for row in rows),
        "plain_translation_failed": sum(row["plain_translation_status"] == "failed" for row in rows),
        "harakat_translation_successful": sum(row["harakat_translation_status"] == "ok" for row in rows),
        "harakat_translation_failed": sum(row["harakat_translation_status"] == "failed" for row in rows),
        "complete_pairs": len(completed_pairs),
        "normalized_outputs_same": same_count,
        "normalized_outputs_different": changed_count,
        "complete_pairs_with_diacritic_marks": sum(
            any(unicodedata.category(character).startswith("M") for character in str(row["qari_harakat"]))
            for row in completed_pairs
        ),
        "different_outputs_with_diacritic_marks": sum(
            row["normalized_outputs_equal"] == "false"
            and any(unicodedata.category(character).startswith("M") for character in str(row["qari_harakat"]))
            for row in completed_pairs
        ),
        "normalization_for_output_comparison": "Unicode NFC, casefold, collapsed whitespace, no spaces before punctuation, terminal .!? removed; comparison signal only.",
        "translation_accuracy": None,
        "translation_accuracy_note": "No Indonesian reference translations are present in the OCR dataset. Output difference is not evidence of which variant is more accurate.",
        "semantic_review_completed": 0,
        "average_latency_sec": {
            "qari_http": _latency_summary(rows, "ocr_http_latency_sec"),
            "qari_inference": _latency_summary(rows, "ocr_inference_latency_sec"),
            "plain_nllb_http": _latency_summary(rows, "plain_http_latency_sec"),
            "plain_nllb_inference": _latency_summary(rows, "plain_inference_latency_sec"),
            "harakat_nllb_http": _latency_summary(rows, "harakat_http_latency_sec"),
            "harakat_nllb_inference": _latency_summary(rows, "harakat_inference_latency_sec"),
        },
        "created_at_utc": datetime.now(timezone.utc).isoformat(),
    }
    summary_path.write_text(json.dumps(summary, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    report = [
        "# Paired Translation Test from QARI Image Outputs",
        "",
        "Each image was sent to QARI once. Its `word` (without harakat) and `harakat` output were then translated separately by the same running local NLLB CPU service with production greedy decoding.",
        "",
        f"- Images: {len(samples)}; QARI successful: {summary['qari_successful']}; QARI failed: {summary['qari_failed']}.",
        f"- QARI `word` and `harakat` differed on {summary['qari_word_harakat_different']} successful OCR outputs; only {summary['qari_harakat_with_diacritic_marks']} `harakat` outputs contained actual Unicode diacritic marks.",
        f"- `harakat_status` counts: {summary['harakat_status_counts']}.",
        f"- {summary['ocr_empty_text_outputs']} successful QARI responses contained no text and were excluded from NLLB; {summary['complete_pairs_with_diacritic_marks']} complete pairs contained diacritic marks, and {summary['different_outputs_with_diacritic_marks']} of those produced different translations.",
        f"- Complete translation pairs: {len(completed_pairs)}; both outputs same after presentation normalization: {same_count}; different: {changed_count}.",
        "- Translation accuracy is not scored because the OCR dataset has no Indonesian references. Different outputs do not show which translation is better.",
        "- Semantic review is pending for every pair. Fill the two semantic review fields in `image_diacritics_predictions.csv` using a qualified Arabic–Indonesian reviewer.",
        "",
        "## Latency",
        "",
        "| Stage/variant | Requests measured | Average HTTP latency | Average model inference latency |",
        "|---|---:|---:|---:|",
    ]
    latency = summary["average_latency_sec"]
    for label, http_key, inference_key in (
        ("QARI OCR", "qari_http", "qari_inference"),
        ("NLLB plain", "plain_nllb_http", "plain_nllb_inference"),
        ("NLLB harakat", "harakat_nllb_http", "harakat_nllb_inference"),
    ):
        http_metrics = latency[http_key]
        inference_metrics = latency[inference_key]
        fmt = lambda item: "n/a" if item["average_sec"] is None else f"{item['average_sec']:.4f} s"
        report.append(f"| {label} | {http_metrics['count']} | {fmt(http_metrics)} | {fmt(inference_metrics)} |")
    report.extend([
        "",
        "## Limitations",
        "",
        "This run measures actual OCR-derived text variants, but it does not estimate translation accuracy. Use a paired manual review or add vetted Indonesian references before making an accuracy claim. `normalized_outputs_same/different` is only a text-change count.",
        "",
    ])
    report_path.write_text("\n".join(report), encoding="utf-8")
    return summary


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Compare NLLB translations of QARI word and harakat from 50 images.")
    parser.add_argument("--ground-truth", type=Path, default=DEFAULT_DATA / "ground_truth.csv")
    parser.add_argument("--images-dir", type=Path, default=DEFAULT_DATA / "images")
    parser.add_argument("--results-dir", type=Path, default=DEFAULT_RESULTS)
    parser.add_argument("--qari-endpoint", default="http://127.0.0.1:8000/recognize")
    parser.add_argument("--nllb-endpoint", default="http://127.0.0.1:8002/translate")
    parser.add_argument("--timeout-sec", type=float, default=180.0)
    parser.add_argument("--confirm-live-run", action="store_true", help="Required before live OCR/translation requests.")
    args = parser.parse_args()
    if not args.confirm_live_run:
        parser.error("Refusing live inference without --confirm-live-run.")
    if args.timeout_sec <= 0:
        parser.error("--timeout-sec must be positive.")
    return args


def main() -> int:
    args = parse_args()
    summary = run_experiment(
        args.ground_truth,
        args.images_dir,
        args.results_dir,
        args.qari_endpoint,
        args.nllb_endpoint,
        args.timeout_sec,
    )
    print(json.dumps(summary, ensure_ascii=False, indent=2))
    return 0 if summary["qari_failed"] == 0 and summary["plain_translation_failed"] == 0 and summary["harakat_translation_failed"] == 0 else 2


if __name__ == "__main__":
    raise SystemExit(main())
