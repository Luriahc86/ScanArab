# NLLB-200 Arabic-to-Indonesian Translation Service

Independent FastAPI service for `arb_Arab` to `ind_Latn` translation. It preserves the
existing endpoints (`/`, `/health`, `/ready`, and `POST /translate`) and has two explicitly
selected backends:

```text
POST /translate -> TranslationService -> NLLB_BACKEND=local -> persistent local NLLB model
                                      -> NLLB_BACKEND=hf    -> Hugging Face InferenceClient
```

It never switches backend automatically. QARI-OCR, ScanArab backend, frontend, and deployment
workflow are outside this module and are not changed here.

For the shared AI service map and local port layout, see [../README.md](../README.md).

## Backends

| Setting | Behaviour | Startup network/model loading |
|---|---|---|
| `NLLB_BACKEND=hf` | Existing `huggingface_hub.InferenceClient` adapter | No inference request at startup |
| `NLLB_BACKEND=local` | Persistent Transformers/PyTorch NLLB model | Loads only files already in `models/` |

The model identity is always `facebook/nllb-200-distilled-600M`. The local adapter uses
`AutoTokenizer`, `AutoModelForSeq2SeqLM`, `torch.inference_mode()`, Indonesian's explicit
`forced_bos_token_id`, greedy generation, and a generation lock so concurrent CPU requests do
not run uncontrolled model generations. CPU is the default; no quantization or CUDA promotion
is performed automatically.

## Setup

From this directory:

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
Copy-Item .env.example .env
```

Keep `HF_TOKEN` only in local `.env`; it is ignored by Git. Configure one backend:

```dotenv
# Shared Hugging Face provider (existing adapter)
NLLB_BACKEND=hf
HF_TOKEN=hf_your_token_here
HF_PROVIDER=hf-inference

# OR persistent local CPU backend
# NLLB_BACKEND=local
# NLLB_MODEL_PATH=models/nllb-200-distilled-600M
# NLLB_DEVICE=cpu
# NLLB_CPU_THREADS=0
# NLLB_MAX_NEW_TOKENS=32
```

`NLLB_MODEL_PATH` may be an absolute path or a path relative to `ai/nllb_translation`. A value
of `0` for `NLLB_CPU_THREADS` retains PyTorch's default. Tune it only after benchmarking.

## Manual local model download

The API never downloads weights, and tests do not download them. Download only when you have
approved the storage/network cost:

```powershell
.\.venv\Scripts\python.exe scripts\download_model.py
```

This puts model files at `models/nllb-200-distilled-600M`. Use `--destination "D:\models\nllb"`
for another location, then set that same absolute path in `NLLB_MODEL_PATH`. Weight files are
ignored by Git; only `models/.gitkeep` is tracked. The downloader uses
`huggingface_hub.snapshot_download` only when the command above is explicitly run.

## Run and test

```powershell
.\scripts\start_api.ps1
```

Swagger: `http://127.0.0.1:8002/docs`

```powershell
.\.venv\Scripts\python.exe -m pytest tests -q
```

For a local backend, FastAPI's lifespan calls the model initializer once per application
process. A successful `GET /ready` reports `backend: local`, `model_loaded: true`, and the
configured device. Missing or invalid local artifacts keep the API alive but make `/ready` and
`/translate` return a clear `503` (`LOCAL_MODEL_NOT_FOUND` or `LOCAL_MODEL_LOAD_FAILED`), never
a fake translation.

Example request:

```powershell
Invoke-RestMethod -Method Post -Uri http://127.0.0.1:8002/translate `
  -ContentType 'application/json' `
  -Body '{"text":"كِتَابٌ","src_lang":"arb_Arab","tgt_lang":"ind_Latn"}'
```

The source text is preserved. Input must be non-empty, uses the fixed language direction, and
is limited by `NLLB_MAX_INPUT_CHARS`; no Arabic normalization or prompt engineering is applied.
`NLLB_MAX_NEW_TOKENS` defaults to 32 for the capstone's 1-3 word scope.

## Benchmark (manual only)

See [benchmarks/README.md](benchmarks/README.md). The script uses ten Arabic vocabulary samples
and records real startup, first-request, warm-request, p95, approximate process RSS, and output.
It has no model download path. It is intentionally not run by pytest or API startup.

## Translation quality evaluation (manual only)

The separate [evaluation/README.md](evaluation/README.md) provides a manually curated 50-sample
Arabic–Indonesian dataset, exact-match/semantic-review workflow, diacritics comparison, decoding
comparison, and context diagnostic. Every real inference command requires `--confirm-live-run`;
the evaluation tools do not change production decoding.

## CPU limitations and future GPU migration

The original 600M-parameter model can require several GB of RAM plus runtime overhead; CPU
latency depends on the processor, RAM pressure, PyTorch build, and thread setting. Do not claim
a latency result before the local benchmark completes. For a future compatible GPU server, set
`NLLB_DEVICE` to that server's supported device value after validating its PyTorch/CUDA runtime;
the current default remains CPU and no automatic device selection occurs.

## Hugging Face provider, errors, and licensing

The remote adapter follows Hugging Face's [translation task documentation](https://huggingface.co/docs/inference-providers/tasks/translation)
and [InferenceClient reference](https://huggingface.co/docs/huggingface_hub/package_reference/inference_client).
`/ready` for `hf` verifies only token configuration and does not prove shared-provider model
availability. Remote provider failures stay explicit (`MODEL_UNAVAILABLE`,
`TRANSLATION_PROVIDER_UNAVAILABLE`, etc.); local failures have their own clear error codes.

Review the `facebook/nllb-200-distilled-600M` model license (CC-BY-NC-4.0) and usage terms before
any non-academic deployment.
