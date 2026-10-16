"""Benchmark a live QARI-OCR service. It never uses a mock response."""

from __future__ import annotations

import argparse
import mimetypes
import statistics
import time
from pathlib import Path

import requests


def main() -> int:
    parser = argparse.ArgumentParser(description="Measure live QARI-OCR API latency.")
    parser.add_argument("image", type=Path, help="Arabic image sent to the live service")
    parser.add_argument("--url", default="http://127.0.0.1:8000", help="QARI API base URL")
    parser.add_argument("--requests", type=int, default=5, help="Number of API requests (minimum 2)")
    parser.add_argument("--server-started-at", type=float, help="Optional perf_counter timestamp from llama-server launch")
    args = parser.parse_args()
    if args.requests < 2 or not args.image.is_file():
        parser.error("Provide an existing image and at least two requests.")

    ready_started = time.perf_counter()
    ready = requests.get(f"{args.url.rstrip('/')}/ready", timeout=10)
    ready.raise_for_status()
    if args.server_started_at is not None:
        print(f"Model startup/readiness time: {ready_started - args.server_started_at:.2f}s")
    else:
        print("Model startup time: not measured (start llama-server separately; pass --server-started-at to record it).")

    samples: list[tuple[float, float]] = []
    content_type = mimetypes.guess_type(args.image.name)[0] or "image/jpeg"
    for _ in range(args.requests):
        started = time.perf_counter()
        with args.image.open("rb") as image:
            response = requests.post(
                f"{args.url.rstrip('/')}/recognize",
                files={"image": (args.image.name, image, content_type)},
                timeout=310,
            )
        total = time.perf_counter() - started
        response.raise_for_status()
        inference = float(response.json()["latency_sec"])
        samples.append((total, inference))

    totals = [sample[0] for sample in samples]
    inference = [sample[1] for sample in samples]
    print(f"First request total API latency: {totals[0]:.2f}s; FastAPI processing/overhead: {totals[0] - inference[0]:.2f}s")
    print(f"Warm requests total API latency: mean={statistics.mean(totals[1:]):.2f}s median={statistics.median(totals[1:]):.2f}s range={min(totals[1:]):.2f}-{max(totals[1:]):.2f}s")
    print(f"Warm inference latency: mean={statistics.mean(inference[1:]):.2f}s median={statistics.median(inference[1:]):.2f}s range={min(inference[1:]):.2f}-{max(inference[1:]):.2f}s")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
