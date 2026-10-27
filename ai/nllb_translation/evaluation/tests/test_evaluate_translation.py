from evaluation.dataset import VocabularySample
from evaluation.evaluate_translation import build_summary, evaluate, parse_args, write_results


def test_evaluate_serializes_multiple_references_without_network(monkeypatch, tmp_path) -> None:
    monkeypatch.setattr("evaluation.evaluate_translation.request_translation", lambda *_args: ("murid", 0.25))
    sample = VocabularySample("1", "طالب", "طَالِبٌ", ("siswa", "murid"), "school", "reviewed_internal", "")
    rows = evaluate([sample], endpoint="http://example.invalid", input_form="plain", timeout_sec=1)
    assert rows[0]["exact_match"] is True
    assert rows[0]["raw_exact_match"] is True
    assert rows[0]["normalized_exact_match"] is True
    assert rows[0]["semantic_review"] == "needs_review"
    assert rows[0]["latency_type"] == "http_end_to_end"
    output = tmp_path / "rows.csv"
    write_results(rows, output)
    assert output.is_file()
    assert build_summary(rows, input_form="plain", endpoint="http://example.invalid")["normalized_exact_match_accuracy"] == 1.0


def test_cli_refuses_live_run_without_confirmation() -> None:
    try:
        parse_args([])
    except SystemExit as error:
        assert error.code == 2
    else:
        raise AssertionError("Expected --confirm-live-run validation.")
