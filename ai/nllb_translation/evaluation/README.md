# NLLB Translation Quality Evaluation

This folder evaluates the existing local NLLB-200 Arabic-to-Indonesian service without
changing production decoding, API schemas, model identity, or OCR. It is intentionally split
between an HTTP baseline runner and controlled direct-model experiments.

Run the commands below from `ai/nllb_translation/`.

## Dataset

[data/vocabulary_50.csv](data/vocabulary_50.csv) contains 50 manually curated Modern Standard
Arabic samples in the ScanArab 1-3 word scope: everyday objects, school vocabulary, verbs,
short phrases, and deliberately ambiguous entries. Each row includes plain Arabic, a diacritized
form, one or more Indonesian references separated by `|`, category, review status, and a note.

References were curated manually from common MSA-to-Indonesian usage; they were **not** generated
by NLLB and are **not expert-validated**. Rows marked `needs_review` are intentionally ambiguous
and must be checked by a qualified Arabic speaker before they are used as a final accuracy claim.
Multiple listed references are all valid for exact-match scoring.

## Scoring and review

- `raw_exact_match` is literal output-to-reference comparison. `Buku.` and `buku` are different.
- `normalized_exact_match` uses Unicode NFC, casefold, collapsed/trimmed whitespace, spaces before
  punctuation cleanup, and terminal punctuation cleanup. Therefore `Buku.` can match `buku`.
  This is a formatting-oriented metric, **not** semantic accuracy.
- `likely_non_indonesian` is only a conservative review signal for clear English markers such as
  `Pencil`; it is not automatic language identification.
- Every derived review row has `semantic_review=needs_review`. Set it manually to exactly one of
  `correct`, `acceptable_alternative`, `partially_correct`, `incorrect`, or `needs_review` after
  human inspection. Semantic accuracy includes only `correct` and `acceptable_alternative` among
  reviewed rows; unreviewed rows are excluded and reported as coverage.
- Latency is labeled either `http_end_to_end` or `internal_inference`; do not compare them as if
  they were identical measurements.

The earlier ten-word local benchmark remains the baseline performance reference and is not
overwritten by these scripts: startup `4.2159 s`, first request `0.5300 s`, warm average
`0.3098 s`, warm median `0.3175 s`, and approximate benchmark-process RSS `2.91 GB`.

## Baseline evaluation through the running API

This avoids loading a duplicate model. Start the service with `NLLB_BACKEND=local`, then run only
after approving 50 HTTP inference requests:

```powershell
.\.venv\Scripts\python.exe evaluation\evaluate_translation.py `
  --input-form plain `
  --output evaluation\results\baseline_results.csv `
  --confirm-live-run
```

For the diacritized version through the same production decoding:

```powershell
.\.venv\Scripts\python.exe evaluation\evaluate_translation.py `
  --input-form diacritized `
  --output evaluation\results\diacritics_results.csv `
  --confirm-live-run
```

## Controlled direct-model experiments

`compare_variants.py` loads one separate local model instance for an experiment. Stop the API
first to avoid two model copies in RAM. It does not change production settings.

For the full reproducible six-way decoding experiment (plain/diacritized × greedy/beam-2/beam-4),
use the dedicated script. It loads the model once, excludes one warmup call, and records only
warm internal-inference latency:

```powershell
.\.venv\Scripts\python.exe evaluation\decoding_experiment.py --confirm-live-run
```

It writes `decoding_predictions.csv`, `decoding_comparison.csv`, and `decoding_report.md`. The
existing HTTP baseline files are preserved: direct experiment latency is not interchangeable with
earlier HTTP end-to-end latency.

```powershell
# Compares greedy, 2-beam, and 4-beam over the 50 plain inputs (150 inferences).
.\.venv\Scripts\python.exe evaluation\compare_variants.py decoding --confirm-live-run

# Compares each plain input with its diacritized counterpart (100 inferences).
.\.venv\Scripts\python.exe evaluation\compare_variants.py diacritics --confirm-live-run

# Runs three documented standalone/context diagnostic pairs (6 inferences).
.\.venv\Scripts\python.exe evaluation\compare_variants.py context --confirm-live-run
```

No command runs live inference without `--confirm-live-run`; none download model files. The
direct experiments retain `arb_Arab`, `ind_Latn`, tokenizer-derived target token ID,
`skip_special_tokens=True`, greedy/beam-only generation, and a fixed `max_new_tokens` unless you
explicitly supply another safe value.

## Results and report

To compare the actual QARI outputs from the same 50 images, prepare the image subset in
`ai/qari_ocr/evaluation/artifacts/paired_diacritics_50/data/`, start QARI and NLLB, then run
the paired live experiment from this directory:

```powershell
..\qari_ocr\.venv\Scripts\python.exe ..\qari_ocr\evaluation\prepare_dataset.py `
  D:\path\to\arabic_ocr_printed_v1.tar `
  --output-dir ..\qari_ocr\evaluation\artifacts\paired_diacritics_50 `
  --min-words 1 --max-words 3

.\.venv\Scripts\python.exe evaluation\evaluate_qari_image_diacritics.py --confirm-live-run
```

This sends 50 images to QARI and translates both its `word` and `harakat` output for each
successful OCR request. It writes `image_diacritics_predictions.csv`,
`image_diacritics_summary.json`, and `image_diacritics_report.md` under that ignored artifact
folder. The OCR corpus has no Indonesian references, so this experiment records paired outputs
and latency only; it cannot claim translation accuracy without references or human review.

Real results are written to the ignored `results/` folder only when an approved command runs:

```text
baseline_results.csv
diacritics_results.csv
decoding_comparison.csv
context_results.csv
```

Existing raw results are immutable evidence. Once baseline and diacritics results exist, derive
the review templates and paired comparison without calling the model:

```powershell
.\.venv\Scripts\python.exe evaluation\prepare_review.py
```

This creates `baseline_results_metrics.csv`, `diacritics_results_metrics.csv`, and
`paired_diacritics_comparison.csv`. Edit the paired file's two semantic-review columns and notes
for manual review. Re-running the preparation command refuses to overwrite those edits unless
`--overwrite-derived` is explicitly supplied.

After manual review, create a factual report from the files that exist:

```powershell
.\.venv\Scripts\python.exe evaluation\generate_report.py
```

It writes `evaluation_summary.json` and `evaluation_report.md`; missing experiment files are
reported as not run, never fabricated. The report gives raw/normalized exact match separately,
semantic-review coverage, paired diacritics outcomes, and latency comparison. Do not change the
production `num_beams=1` configuration until manual semantic review and latency measurements
demonstrate a consistent improvement.
