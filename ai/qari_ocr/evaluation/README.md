# QARI-OCR CER/WER Evaluation

This module evaluates the existing persistent QARI-OCR FastAPI service. It does not change the OCR prompt, model GGUF, llama-server arguments, production preprocessing, backend, or frontend.

The intended source is [medyas/arabic-ocr-printed-500k](https://huggingface.co/datasets/medyas/arabic-ocr-printed-500k). Its local archive contains 2,000 validation images (`val_*.jpg`) and `gt_logical.jsonl`; evaluation uses `logical_gt`, never `visual_label`. The dataset card describes the corpus as synthetic printed Arabic and licenses it CC-BY-SA-4.0.

## Layout

```text
evaluation/
|- prepare_dataset.py       # deterministic, selective local-tar extraction
|- evaluate_ocr.py          # deliberate live API evaluation
|- metrics.py               # NFC-aware CER/WER utilities
|- paths.py                 # canonical generated-artifact locations
|- artifacts/               # all generated data/results, ignored by Git
|  |- general_50/           # general printed-Arabic baseline
|  |- scope_1_3_words/      # word-count-only scope experiment
|  `- scope_1_3_arabic/     # strict Arabic-only scope experiment
`- tests/                   # no-model unit tests
```

## Prepare the local archive

Do not download the 3.87 GB archive from this module. Obtain `arabic_ocr_printed_v1.tar` manually, then run from `ai/qari_ocr/`:

```powershell
.\.venv\Scripts\python.exe evaluation\prepare_dataset.py D:\path\to\arabic_ocr_printed_v1.tar
```

The script reads only `gt_logical.jsonl`, deterministically chooses 50 unique `val_*.jpg` records using seed `42`, then extracts only those 50 images. By default it writes to `artifacts/general_50/data/`, including `ground_truth.csv` with `filename`, `ground_truth`, and `original_path`, plus `dataset_metadata.json` with source/seed/selected samples.

Each prepared image is an exact 200×169 pixel JPEG. Large images are downscaled with LANCZOS while retaining aspect ratio; all images are centered on a white canvas. Smaller images are not enlarged.

### Prepare the capstone-scope subset (1-3 words)

The original `artifacts/general_50/` benchmark remains the general-line baseline. To keep it intact, prepare the capstone-scope benchmark in a separate artifact folder:

```powershell
.\.venv\Scripts\python.exe evaluation\prepare_dataset.py D:\path\to\arabic_ocr_printed_v1.tar --output-dir evaluation\artifacts\scope_1_3_words --min-words 1 --max-words 3
```

The inclusive word count is calculated only from `logical_gt`, after Unicode NFC normalization and whitespace collapsing. Selection filters validation records first, then deterministically selects 50 unique samples with seed `42`. The new `artifacts/scope_1_3_words/data/dataset_metadata.json` records the filter, seed, source, and selected samples.

### Prepare the playbook-aligned Arabic-only subset

For the strict capstone scope, exclude labels containing digits or non-Arabic letters and keep the output separate from the earlier word-count-only subset:

```powershell
.\.venv\Scripts\python.exe evaluation\prepare_dataset.py D:\path\to\arabic_ocr_printed_v1.tar --output-dir evaluation\artifacts\scope_1_3_arabic --min-words 1 --max-words 3 --arabic-text-only
```

`--arabic-text-only` permits Arabic letters, harakat, whitespace, and punctuation. It excludes numeric-only labels, mixed Arabic/Latin labels, and Latin-only labels. The exact policy is recorded in `artifacts/scope_1_3_arabic/data/dataset_metadata.json`.

### Prepare offline preprocessing experiments

Do not change production preprocessing before measurement. The following command creates same-sized copies for controlled A/B testing: `baseline` (RGB copy), `autocontrast`, and `contrast_1_3`. It does not crop, rotate, resize, or alter the production API.

```powershell
.\.venv\Scripts\python.exe evaluation\prepare_preprocessing_variants.py `
  --input-dir evaluation\artifacts\scope_1_3_arabic\data\images `
  --output-dir evaluation\artifacts\scope_1_3_arabic\preprocessing_variants
```

When the API is ready and a live run is approved, evaluate each variant against the same ground truth, saving each result separately. Example for autocontrast:

```powershell
.\.venv\Scripts\python.exe evaluation\evaluate_ocr.py `
  --ground-truth evaluation\artifacts\scope_1_3_arabic\data\ground_truth.csv `
  --images-dir evaluation\artifacts\scope_1_3_arabic\preprocessing_variants\autocontrast `
  --results-dir evaluation\artifacts\scope_1_3_arabic\experiments\autocontrast `
  --confirm-live-run
```

#### Experiment decision rule

`baseline` is the production-equivalent reference. A preprocessing candidate may be promoted only when all of the following are true:

1. It uses the identical prepared images, ground truth, endpoint, and normalization rule as `baseline`.
2. Every request succeeds; failed requests are not treated as recognition errors or silently dropped.
3. It improves both corpus CER and corpus WER relative to `baseline`; lower is better for both.
4. Exact-match accuracy and latency are tie-breakers only. A higher exact-match rate does not override worse CER or WER.

For the recorded `scope_1_3_arabic` experiment, retain `baseline`: it has the lowest CER (17.41%) and WER (44.44%). `autocontrast` has a slightly higher exact-match rate but worse CER/WER, while `contrast_1_3` is worse on all recognition metrics. Therefore neither candidate changes the production preprocessing.

## Run the live evaluation

First confirm the model server and API are running. In this local repository the QARI API uses port `8001`, not `8000`, because the existing backend reserves `8000`.

```powershell
Invoke-WebRequest http://127.0.0.1:8001/ready
```

The evaluator refuses to send any OCR request unless the explicit confirmation flag is present:

```powershell
.\.venv\Scripts\python.exe evaluation\evaluate_ocr.py --confirm-live-run
```

For a deployment where QARI serves on `8000`, override the endpoint:

```powershell
.\.venv\Scripts\python.exe evaluation\evaluate_ocr.py --endpoint http://127.0.0.1:8000/recognize --confirm-live-run
```

This sends one image at a time to the already running API. It never starts, stops, reloads, or reconfigures the model server.

To evaluate the separate 1-3-word subset, use its inputs and an isolated results folder. This remains a live run and therefore still requires the explicit confirmation flag:

```powershell
.\.venv\Scripts\python.exe evaluation\evaluate_ocr.py `
  --ground-truth evaluation\artifacts\scope_1_3_words\data\ground_truth.csv `
  --images-dir evaluation\artifacts\scope_1_3_words\data\images `
  --results-dir evaluation\artifacts\scope_1_3_words\results `
  --confirm-live-run
```

If a run has failed HTTP/inference rows, retry only those rows while preserving all earlier successful predictions:

```powershell
.\.venv\Scripts\python.exe evaluation\evaluate_ocr.py `
  --ground-truth evaluation\artifacts\scope_1_3_words\data\ground_truth.csv `
  --images-dir evaluation\artifacts\scope_1_3_words\data\images `
  --results-dir evaluation\artifacts\scope_1_3_words\results `
  --retry-failed-from evaluation\artifacts\scope_1_3_words\results\predictions.csv `
  --confirm-live-run
```

## Metrics and outputs

Text is normalized with Unicode NFC, whitespace is collapsed to one space, and leading/trailing whitespace is removed. No Arabic letters, harakat, tatweel, punctuation, or digits are removed. CER and WER use Levenshtein distance. Corpus CER/WER are total edit distance divided by total reference characters/words across successful requests—not an average of per-image rates.

Generated files:

- `results/predictions.csv`: one row per image, including `status`; failed HTTP/inference requests have no invented prediction or score.
- `results/summary.json`: aggregate metrics, latency, endpoint, normalization rule, and available hardware details.
- `results/evaluation_report.md`: concise human-readable summary.

Run unit tests without models, data, or API calls:

```powershell
.\.venv\Scripts\python.exe -m pytest evaluation\tests -q
```
