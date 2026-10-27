"""Generate a factual Markdown report from already-produced evaluation files."""

from __future__ import annotations

import argparse
import csv
import json
import statistics
from pathlib import Path

try:
    from .metrics import canonical_semantic_label, summarize_exact_matches
    from .prepare_review import paired_semantic_summary
except ImportError:  # pragma: no cover - documented direct CLI path.
    from metrics import canonical_semantic_label, summarize_exact_matches
    from prepare_review import paired_semantic_summary


MODULE_DIR = Path(__file__).resolve().parent


def load_rows(path: Path) -> list[dict[str, object]]:
    if not path.is_file():
        return []
    with path.open("r", encoding="utf-8", newline="") as handle:
        return list(csv.DictReader(handle))


def _latencies(rows: list[dict[str, object]]) -> list[float]:
    values: list[float] = []
    for row in rows:
        if row.get("status") != "ok" or not row.get("latency_sec"):
            continue
        try:
            values.append(float(row["latency_sec"]))
        except (TypeError, ValueError):
            continue
    return values


def apply_paired_manual_reviews(
    baseline: list[dict[str, object]], diacritics: list[dict[str, object]], paired_rows: list[dict[str, object]]
) -> tuple[list[dict[str, object]], list[dict[str, object]]]:
    """Overlay only reviewer-entered labels from the paired sheet for report calculation."""
    paired_by_id = {str(row.get("id")): row for row in paired_rows}

    def apply(rows: list[dict[str, object]], prefix: str) -> list[dict[str, object]]:
        updated: list[dict[str, object]] = []
        for row in rows:
            copy = dict(row)
            paired = paired_by_id.get(str(row.get("id")))
            if paired is not None:
                copy["semantic_review"] = canonical_semantic_label(paired.get(f"{prefix}_semantic_review"))
                copy["review_notes"] = paired.get(f"{prefix}_review_notes", "")
            updated.append(copy)
        return updated

    return apply(baseline, "baseline"), apply(diacritics, "diacritics")


def _rate(value: float | None) -> str:
    return "not available" if value is None else f"{value:.2%}"


def _section(lines: list[str], name: str, rows: list[dict[str, object]], summary: dict[str, object]) -> None:
    lines.extend([f"### {name}", ""])
    if not rows:
        lines.extend(["Not run; no result file was found.", ""])
        summary[name] = {"status": "not_run"}
        return
    if name == "Decoding" and "total_samples" in rows[0]:
        summary[name] = {"status": "completed", "configurations": rows}
        lines.extend(
            [
                "| Input | Decoding | Normalized EM | Average internal latency | Semantic coverage |",
                "|---|---|---:|---:|---:|",
            ]
        )
        for row in rows:
            lines.append(
                f"| {row.get('input_variant')} | {row.get('decoding')} | "
                f"{float(row.get('normalized_exact_match_accuracy', 0)):.2%} | "
                f"{float(row.get('average_latency_sec', 0)):.4f} s | "
                f"{float(row.get('semantic_review_coverage', 0)):.2%} |"
            )
        lines.extend(
            [
                "",
                "Detailed recorded prediction changes, raw exact match, p95, and max latency are in `decoding_report.md`; no semantic conclusion is available without completed labels.",
                "",
            ]
        )
        return
    if name == "Context" and "normalized_match_signal" in rows[0]:
        signals: dict[str, int] = {}
        for row in rows:
            signal = str(row.get("normalized_match_signal"))
            signals[signal] = signals.get(signal, 0) + 1
        summary[name] = {"status": "completed", "paired_cases": len(rows), "normalized_match_signals": signals}
        lines.extend(
            [
                f"- Paired context cases: {len(rows)} (plain and diacritized forms).",
                "- Semantic review coverage: 0.00%; normalized-match signals are not semantic conclusions.",
            ]
        )
        for signal, count in sorted(signals.items()):
            lines.append(f"- {signal}: {count}")
        lines.extend(["", "Detailed outputs, separate references, and latency are in `context_report.md`.", ""])
        return
    metrics = summarize_exact_matches(rows)
    latencies = _latencies(rows)
    summary[name] = metrics
    lines.extend(
        [
            f"- Rows / successful: {metrics['total_rows']} / {metrics['successful_rows']}",
            f"- Raw exact-match accuracy: {_rate(metrics['raw_exact_match_accuracy'])} ({metrics['raw_exact_matches']} matches)",
            f"- Normalized exact-match accuracy: {_rate(metrics['normalized_exact_match_accuracy'])} ({metrics['normalized_exact_matches']} matches)",
            f"- Human review coverage: {_rate(metrics['review_coverage'])} ({metrics['reviewed_rows']} reviewed)",
            f"- Human-reviewed semantic accuracy: {_rate(metrics['semantic_accuracy'])}",
            f"- Average {rows[0].get('latency_type', 'recorded')} latency: {statistics.mean(latencies):.4f} s" if latencies else "- Latency: unavailable.",
            "",
        ]
    )
    candidates = [
        row
        for row in rows
        if row.get("status") == "ok"
        and (
            canonical_semantic_label(row.get("semantic_review")) == "incorrect"
            or str(row.get("likely_non_indonesian")).casefold() in {"true", "1"}
            or str(row.get("normalized_exact_match", row.get("exact_match"))).casefold() not in {"true", "1"}
        )
    ]
    if candidates:
        lines.extend(["Unresolved candidates requiring human review:", ""])
        for row in candidates[:10]:
            lines.append(
                f"- `{row.get('arabic', '')}` -> `{row.get('predicted_text', '')}` "
                f"(reference: `{row.get('reference_indonesian', '')}`; label: `{canonical_semantic_label(row.get('semantic_review'))}`)"
            )
        lines.append("")


def build_report(
    sections: dict[str, list[dict[str, object]]], paired_rows: list[dict[str, object]] | None = None
) -> tuple[str, dict[str, object]]:
    lines = [
        "# NLLB Arabic-Indonesian Evaluation Report",
        "",
        "This report uses only stored result files. It does not run inference and never invents semantic labels.",
        "",
        "## Model configuration",
        "",
        "- Model: `facebook/nllb-200-distilled-600M`",
        "- Direction: `arb_Arab` -> `ind_Latn`",
        "- Production baseline: persistent local CPU, greedy (`num_beams=1`), `max_new_tokens=32`.",
        "- Tokenizer/model configuration is unchanged: source language is `arb_Arab`, target token is derived from `ind_Latn`, and decode uses `skip_special_tokens=True`.",
        "",
        "## Dataset and metric rules",
        "",
        "- 50 manually curated Arabic vocabulary and short-phrase entries; alternatives separated by `|` are allowed references.",
        "- Raw exact match is literal and intentionally strict.",
        "- Normalized exact match uses Unicode NFC, casefold, whitespace cleanup, spaces-before-punctuation cleanup, and terminal-punctuation cleanup. It is a formatting metric, not semantic accuracy.",
        "- Semantic labels are only `correct`, `acceptable_alternative`, `partially_correct`, `incorrect`, or `needs_review`. Only completed labels contribute to semantic accuracy.",
        "",
        "## Translation results",
        "",
    ]
    summary: dict[str, object] = {}
    for name, rows in sections.items():
        _section(lines, name, rows, summary)

    lines.extend(["## Paired plain vs diacritized comparison", ""])
    if not paired_rows:
        lines.extend(["Not prepared; run `prepare_review.py` after both raw result files exist.", ""])
        summary["paired_diacritics"] = {"status": "not_prepared"}
    else:
        paired = paired_semantic_summary(paired_rows)
        summary["paired_diacritics"] = paired
        lines.extend(
            [
                f"- Pairs: {paired['total_pairs']}",
                f"- Improvement / regression / unchanged: {paired['improvement']} / {paired['regression']} / {paired['unchanged']}",
                f"- Unreviewed: {paired['unreviewed']}",
                f"- Paired human-review coverage: {_rate(paired['paired_review_coverage'])}",
                "",
            ]
        )

    baseline = sections.get("Baseline", [])
    diacritics = sections.get("Diacritics", [])
    baseline_latency, diacritics_latency = _latencies(baseline), _latencies(diacritics)
    lines.extend(["## Latency comparison", ""])
    if baseline_latency and diacritics_latency:
        difference = statistics.mean(diacritics_latency) - statistics.mean(baseline_latency)
        lines.extend(
            [
                f"- Baseline average HTTP latency: {statistics.mean(baseline_latency):.4f} s.",
                f"- Diacritics average HTTP latency: {statistics.mean(diacritics_latency):.4f} s.",
                f"- Diacritics minus baseline: {difference:+.4f} s.",
                "",
            ]
        )
    else:
        lines.extend(["Latency comparison unavailable until both experiments are present.", ""])

    lines.extend(
        [
            "## Decoding and context experiments",
            "",
            "Decoding compares greedy, beam 2, and beam 4 only when `decoding_comparison.csv` exists. Context is diagnostic only and does not authorize adding context to production inputs.",
            "",
            "## Recommendation",
            "",
            "Keep production greedy decoding unchanged unless completed manual semantic review and executed decoding results demonstrate a consistent quality improvement with an acceptable latency trade-off. Do not infer semantic accuracy from normalized exact match alone.",
            "",
        ]
    )
    return "\n".join(lines), summary


def parse_args(argv: list[str] | None = None) -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="Create a report from already-generated evaluation result CSV files.")
    parser.add_argument("--results-dir", type=Path, default=MODULE_DIR / "results")
    parser.add_argument("--report", type=Path, default=MODULE_DIR / "results" / "evaluation_report.md")
    parser.add_argument("--summary", type=Path, default=MODULE_DIR / "results" / "evaluation_summary.json")
    return parser.parse_args(argv)


def main(argv: list[str] | None = None) -> int:
    args = parse_args(argv)
    # Derived files preserve raw experiment outputs. Fall back only for reports created before preparation.
    sections = {
        "Baseline": load_rows(args.results_dir / "baseline_results_metrics.csv") or load_rows(args.results_dir / "baseline_results.csv"),
        "Diacritics": load_rows(args.results_dir / "diacritics_results_metrics.csv") or load_rows(args.results_dir / "diacritics_results.csv"),
        "Decoding": load_rows(args.results_dir / "decoding_comparison.csv"),
        "Context": load_rows(args.results_dir / "context_comparison.csv") or load_rows(args.results_dir / "context_results.csv"),
    }
    paired_rows = load_rows(args.results_dir / "paired_diacritics_comparison.csv")
    sections["Baseline"], sections["Diacritics"] = apply_paired_manual_reviews(
        sections["Baseline"], sections["Diacritics"], paired_rows
    )
    report, summary = build_report(sections, paired_rows)
    args.report.parent.mkdir(parents=True, exist_ok=True)
    args.report.write_text(report, encoding="utf-8")
    args.summary.write_text(json.dumps(summary, ensure_ascii=False, indent=2), encoding="utf-8")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
