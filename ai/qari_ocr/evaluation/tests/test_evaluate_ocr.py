import csv
from pathlib import Path

from evaluation import evaluate_ocr


def test_retry_failed_only_sends_previous_failures(tmp_path: Path, monkeypatch) -> None:
    images_directory = tmp_path / "images"
    images_directory.mkdir()
    (images_directory / "ok.jpg").write_bytes(b"image")
    (images_directory / "failed.jpg").write_bytes(b"image")
    ground_truth_path = tmp_path / "ground_truth.csv"
    with ground_truth_path.open("w", newline="", encoding="utf-8") as output:
        writer = csv.DictWriter(output, fieldnames=["filename", "ground_truth", "original_path"])
        writer.writeheader()
        writer.writerows([
            {"filename": "ok.jpg", "ground_truth": "alpha", "original_path": "images/ok.jpg"},
            {"filename": "failed.jpg", "ground_truth": "beta", "original_path": "images/failed.jpg"},
        ])
    previous_path = tmp_path / "predictions.csv"
    with previous_path.open("w", newline="", encoding="utf-8") as output:
        writer = csv.DictWriter(output, fieldnames=evaluate_ocr.PREDICTION_FIELDS)
        writer.writeheader()
        writer.writerows([
            {
                "filename": "ok.jpg", "ground_truth": "alpha", "predicted_word": "alpha",
                "confidence": 0.9, "cer": 0, "wer": 0, "exact_match": True,
                "latency_sec": 1.0, "status": "ok",
            },
            {
                "filename": "failed.jpg", "ground_truth": "beta", "predicted_word": "",
                "confidence": "", "cer": "", "wer": "", "exact_match": "",
                "latency_sec": "", "status": "http_502",
            },
        ])

    sent: list[str] = []

    def fake_evaluate(rows, _images_directory, _endpoint, _timeout_seconds):
        sent.extend(row["filename"] for row in rows)
        return [{
            "filename": "failed.jpg", "ground_truth": "beta", "predicted_word": "beta",
            "confidence": 0.9, "cer": 0.0, "wer": 0.0, "exact_match": True,
            "latency_sec": 1.0, "status": "ok", "_character_distance": 0,
            "_character_count": 4, "_word_distance": 0, "_word_count": 1,
        }]

    monkeypatch.setattr(evaluate_ocr, "_evaluate_rows", fake_evaluate)
    retried = evaluate_ocr.retry_failed(
        ground_truth_path, images_directory, previous_path, "http://example.test/recognize", 1.0
    )

    assert sent == ["failed.jpg"]
    assert [row["status"] for row in retried] == ["ok", "ok"]
    assert retried[0]["predicted_word"] == "alpha"
