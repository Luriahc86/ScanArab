from evaluation.metrics import (
    exact_match,
    likely_non_indonesian,
    normalize_formatting,
    normalize_vocabulary,
    raw_exact_match,
    semantic_score,
    summarize_exact_matches,
)


def test_raw_and_normalized_metrics_are_explicit() -> None:
    assert normalize_formatting("  Guru   . ") == "Guru."
    assert normalize_vocabulary("  Buku. ") == "buku"
    assert raw_exact_match("Buku.", ("buku",)) is False
    assert exact_match("siswa", ("murid", "siswa")) is True
    assert exact_match("Buku.", ("buku",)) is True


def test_language_signal_is_conservative_and_summary_reads_csv_booleans() -> None:
    assert likely_non_indonesian("Pencil .") is True
    assert likely_non_indonesian("pena") is False
    summary = summarize_exact_matches(
        [
            {"status": "ok", "exact_match": "False"},
            {"status": "ok", "exact_match": "True"},
            {"status": "failed", "exact_match": "True"},
        ]
    )
    assert summary["normalized_exact_matches"] == 1
    assert summary["normalized_exact_match_accuracy"] == 0.5
    assert summary["raw_exact_matches"] == 0
    assert summary["review_coverage"] == 0.0
    assert summary["semantic_accuracy"] is None
    assert semantic_score("acceptable_alternative") == semantic_score("correct")
