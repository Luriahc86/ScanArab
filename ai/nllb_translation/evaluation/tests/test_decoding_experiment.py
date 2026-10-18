from evaluation.dataset import VocabularySample
from evaluation.decoding_experiment import (
    analyze_changes,
    collect_change_cases,
    run_experiment,
    summarize_configuration,
    validate_num_beams,
)


class FakeRunner:
    def __init__(self) -> None:
        self.loads = 0
        self.calls = []

    def load(self) -> None:
        self.loads += 1

    def translate(self, text: str, *, num_beams: int, max_new_tokens: int) -> str:
        self.calls.append((text, num_beams, max_new_tokens))
        if text == "بيت" and num_beams == 1:
            return "Pete."
        if text == "بيت" and num_beams in {2, 4}:
            return "Rumah."
        return "Buku."


def _sample() -> VocabularySample:
    return VocabularySample("1", "بيت", "بَيْتٌ", ("rumah",), "everyday", "reviewed_internal", "")


def test_controlled_experiment_reuses_one_runner_for_six_configurations() -> None:
    runner = FakeRunner()
    rows, _startup = run_experiment(runner, [_sample()], max_new_tokens=32)
    assert runner.loads == 1
    assert len(rows) == 6
    # One excluded warmup plus six measured calls; the model is not reloaded between variants.
    assert len(runner.calls) == 7
    assert {row["num_beams"] for row in rows} == {1, 2, 4}
    assert all(row["latency_type"] == "internal_inference_warm" for row in rows)


def test_summary_and_change_analysis_distinguish_normalized_metrics() -> None:
    runner = FakeRunner()
    rows, _ = run_experiment(runner, [_sample()], max_new_tokens=32)
    summary = summarize_configuration(rows)
    plain_greedy = next(row for row in summary if row["input_variant"] == "plain" and row["num_beams"] == 1)
    plain_beam = next(row for row in summary if row["input_variant"] == "plain" and row["num_beams"] == 2)
    assert plain_greedy["normalized_exact_match_accuracy"] == 0.0
    assert plain_beam["normalized_exact_match_accuracy"] == 1.0
    assert plain_beam["human_validated_semantic_accuracy"] is None
    analysis = analyze_changes(rows)
    assert analysis["plain"]["beam_2_corrects_normalized_mismatch"] == 1
    cases = collect_change_cases(rows)
    assert cases["plain"]["beam_2"]["corrects_normalized_mismatch"][0]["beam_prediction"] == "Rumah."


def test_beam_validation_rejects_uncontrolled_values() -> None:
    assert validate_num_beams(4) == 4
    try:
        validate_num_beams(3)
    except ValueError as error:
        assert "1, 2, and 4" in str(error)
    else:
        raise AssertionError("Expected unsupported beam count to fail.")
