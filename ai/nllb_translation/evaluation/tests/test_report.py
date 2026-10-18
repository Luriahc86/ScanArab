from evaluation.generate_report import apply_paired_manual_reviews, build_report


def test_report_marks_missing_experiments_as_not_run() -> None:
    report, summary = build_report({"Baseline": [], "Diacritics": []})
    assert "Not run" in report
    assert summary["Baseline"] == {"status": "not_run"}


def test_paired_sheet_drives_semantic_review_without_rewriting_metrics_files() -> None:
    baseline = [{"id": "1", "semantic_review": "needs_review"}]
    diacritics = [{"id": "1", "semantic_review": "needs_review"}]
    paired = [
        {
            "id": "1",
            "baseline_semantic_review": "incorrect",
            "baseline_review_notes": "wrong meaning",
            "diacritics_semantic_review": "correct",
            "diacritics_review_notes": "correct meaning",
        }
    ]
    reviewed_baseline, reviewed_diacritics = apply_paired_manual_reviews(baseline, diacritics, paired)
    assert reviewed_baseline[0]["semantic_review"] == "incorrect"
    assert reviewed_diacritics[0]["semantic_review"] == "correct"


def test_report_summarizes_context_signals_without_claiming_semantic_accuracy() -> None:
    report, summary = build_report(
        {"Context": [{"normalized_match_signal": "context_changes_to_normalized_match"}]}
    )
    assert "Semantic review coverage: 0.00%" in report
    assert summary["Context"]["normalized_match_signals"] == {"context_changes_to_normalized_match": 1}
