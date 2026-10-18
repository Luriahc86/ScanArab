from evaluation.prepare_review import enrich_rows, pair_rows, paired_semantic_summary


def _raw(identifier: str, prediction: str, review: str = "needs_review") -> dict[str, str]:
    return {
        "id": identifier,
        "arabic": "بيت",
        "reference_indonesian": "rumah|kediaman",
        "predicted_text": prediction,
        "semantic_review": review,
        "status": "ok",
        "latency_sec": "0.3",
    }


def test_preparation_keeps_raw_metric_separate_and_pairs_rows() -> None:
    baseline = enrich_rows([_raw("1", "Rumah.", "incorrect")])
    diacritics = enrich_rows([_raw("1", "Rumah", "correct")])
    assert baseline[0]["raw_exact_match"] is False
    assert baseline[0]["normalized_exact_match"] is True
    paired = pair_rows(baseline, diacritics)
    summary = paired_semantic_summary(paired)
    assert summary["improvement"] == 1
    assert summary["paired_review_coverage"] == 1.0


def test_unreviewed_pairs_are_excluded_from_semantic_comparison() -> None:
    paired = pair_rows(enrich_rows([_raw("1", "Rumah.")]), enrich_rows([_raw("1", "Rumah")]))
    summary = paired_semantic_summary(paired)
    assert summary["unreviewed"] == 1
    assert summary["reviewed_pairs"] == 0
