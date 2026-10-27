from pathlib import Path

import pytest

from evaluation.context_experiment import ContextCase, build_comparison, load_context_cases, run_experiment, summarize


class FakeRunner:
    def __init__(self) -> None:
        self.loads = 0
        self.calls = []

    def load(self) -> None:
        self.loads += 1

    def translate(self, text: str, *, num_beams: int, max_new_tokens: int) -> str:
        self.calls.append((text, num_beams, max_new_tokens))
        return "Ini rumah." if "هذا" in text or "هَذَا" in text else "Pete."


def _case() -> ContextCase:
    return ContextCase(
        "1", "4", "ambiguous_noun", "بيت", "بَيْتٌ", ("rumah",), "هذا بيت", "هَذَا بَيْتٌ", ("ini rumah",), "diagnostic"
    )


def test_context_dataset_validates_source_ids_against_vocabulary() -> None:
    root = Path(__file__).parents[1]
    cases = load_context_cases(root / "data" / "context_cases_v2.csv", root / "data" / "vocabulary_50.csv")
    assert len(cases) == 7
    assert cases[0].source_id == "4"


def test_context_dataset_rejects_unknown_source_id(tmp_path) -> None:
    dataset = tmp_path / "context.csv"
    dataset.write_text(
        "case_id,source_id,category,standalone_plain,standalone_diacritized,standalone_references,context_plain,context_diacritized,context_references,notes\n"
        "1,999,a,بيت,بَيْتٌ,rumah,هذا بيت,هَذَا بَيْتٌ,ini rumah,x\n",
        encoding="utf-8",
    )
    vocabulary = Path(__file__).parents[1] / "data" / "vocabulary_50.csv"
    with pytest.raises(ValueError, match="Invalid context case"):
        load_context_cases(dataset, vocabulary)


def test_context_experiment_reuses_model_and_keeps_semantic_review_manual() -> None:
    runner = FakeRunner()
    rows, _startup = run_experiment(runner, [_case()], max_new_tokens=32)
    assert runner.loads == 1
    assert len(rows) == 4
    assert len(runner.calls) == 5  # one excluded warmup plus plain/diacritized x standalone/context
    comparison = build_comparison(rows)
    assert comparison[0]["normalized_match_signal"] == "context_changes_to_normalized_match"
    assert comparison[0]["semantic_conclusion"] == "needs_review"
    assert all(row["semantic_review"] == "needs_review" for row in rows)
    assert summarize(rows)[0]["semantic_review_coverage"] == 0.0
