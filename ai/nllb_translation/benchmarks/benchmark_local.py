"""Opt-in local NLLB benchmark. It never downloads model files."""

from __future__ import annotations

import argparse
import csv
import json
import math
import statistics
import sys
import time
from pathlib import Path
from urllib.request import Request, urlopen


MODULE_DIR = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(MODULE_DIR))

from config import Settings
from exceptions import TranslationServiceError
from local_client import LocalNLLBTranslationClient
from translation_service import TranslationService


def percentile_95(values: list[float]) -> float | None:
    if not values:
        return None
    ordered = sorted(values)
    return ordered[min(math.ceil(0.95 * len(ordered)) - 1, len(ordered) - 1)]


def process_rss_bytes() -> int | None:
    try:
        import psutil

        return psutil.Process().memory_info().rss
    except ImportError:
        return None


def read_samples(path: Path) -> list[str]:
    with path.open("r", encoding="utf-8", newline="") as handle:
        return [row["text"] for row in csv.DictReader(handle) if row.get("text", "").strip()]


def call_http(url: str, text: str) -> tuple[dict, float]:
    body = json.dumps({"text": text, "src_lang": "arb_Arab", "tgt_lang": "ind_Latn"}).encode("utf-8")
    request = Request(url, data=body, headers={"Content-Type": "application/json"}, method="POST")
    started = time.perf_counter()
    with urlopen(request, timeout=300) as response:  # nosec B310 - URL is explicit CLI input.
        payload = json.loads(response.read().decode("utf-8"))
    return payload, round(time.perf_counter() - started, 4)


def summarize(values: list[float]) -> dict[str, float | None]:
    return {
        "average_sec": round(statistics.mean(values), 4) if values else None,
        "median_sec": round(statistics.median(values), 4) if values else None,
        "min_sec": round(min(values), 4) if values else None,
        "max_sec": round(max(values), 4) if values else None,
        "p95_sec": round(percentile_95(values), 4) if percentile_95(values) is not None else None,
    }


def main() -> int:
    parser = argparse.ArgumentParser(description="Benchmark an already-downloaded local NLLB model.")
    parser.add_argument("--model-path", default=str(MODULE_DIR / "models" / "nllb-200-distilled-600M"))
    parser.add_argument("--samples", default=str(Path(__file__).with_name("vocabulary_samples.csv")))
    parser.add_argument("--results", default=str(Path(__file__).with_name("results") / "local_benchmark.json"))
    parser.add_argument("--http-url", help="Optional running local API URL, e.g. http://127.0.0.1:8002/translate")
    args = parser.parse_args()

    samples = read_samples(Path(args.samples))
    if not samples:
        raise SystemExit("No vocabulary samples were found.")
    settings = Settings(nllb_backend="local", nllb_model_path=args.model_path)
    backend = LocalNLLBTranslationClient(settings)
    service = TranslationService(settings, backend=backend)

    startup_started = time.perf_counter()
    service.startup()
    startup_sec = round(time.perf_counter() - startup_started, 4)
    try:
        service.readiness()
    except TranslationServiceError as error:
        print(f"Local model is not ready ({error.error_code}): {error.public_message}", file=sys.stderr)
        print("Run scripts/download_model.py explicitly, then retry this benchmark.", file=sys.stderr)
        return 2

    rows: list[dict] = []
    for index, text in enumerate(samples):
        result = service.translate(text, "arb_Arab", "ind_Latn")
        row = {
            "index": index + 1,
            "text": text,
            "translated_text": result.translated_text,
            "internal_latency_sec": result.latency_sec,
        }
        if args.http_url:
            response, http_latency = call_http(args.http_url, text)
            row["http_latency_sec"] = http_latency
            row["http_translated_text"] = response.get("translated_text")
        rows.append(row)

    latencies = [row["internal_latency_sec"] for row in rows]
    report = {
        "model": settings.nllb_model_id,
        "model_path": str(settings.resolved_model_path),
        "device": settings.nllb_device,
        "startup_sec": startup_sec,
        "first_request_sec": latencies[0],
        "warm_requests": summarize(latencies[1:]),
        "all_requests": summarize(latencies),
        "approximate_process_rss_bytes": process_rss_bytes(),
        "samples": rows,
    }
    result_path = Path(args.results)
    result_path.parent.mkdir(parents=True, exist_ok=True)
    result_path.write_text(json.dumps(report, ensure_ascii=False, indent=2), encoding="utf-8")
    print(json.dumps(report, ensure_ascii=False, indent=2))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
