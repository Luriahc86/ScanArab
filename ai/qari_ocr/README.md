# QARI-OCR independent AI service

Service FastAPI ini menerima satu gambar Arab, menerapkan preprocessing QARI yang tervalidasi, lalu mengirimkannya ke `llama-server` yang sudah persistent. Google Colab hanya dipakai untuk eksperimen/benchmark sebelumnya; bukan dependency runtime.

> Anggota AI/ML baru dapat mengikuti panduan cepat Windows/GPU di [TEAM_SETUP.md](TEAM_SETUP.md).
> Status implementasi dibandingkan playbook dan hasil benchmark lokal ada di [PROGRESS.md](PROGRESS.md).

```
Android -> existing backend -> QARI service (:8001 locally) -> llama-server (:8081) -> QARI-OCR model
```

`llama-server` memuat Qwen3-VL satu kali saat startup. FastAPI tidak pernah memuat model, membuat subprocess, atau menjalankan instance model per request.

## Files and model

```
qari_ocr/
├── main.py                 # routes FastAPI
├── qari_service.py         # preprocessing, inference, parsing
├── config.py               # environment configuration
├── schemas.py              # response models
├── models/                 # manually copied GGUF files; ignored by Git
├── scripts/                # Windows and Linux startup scripts
├── evaluation/             # CER/WER code, tests, and ignored artifacts/
└── tests/                  # mock unit/API tests and live benchmark
```

Copy these files manually into `models/`; they are deliberately not downloaded, converted, quantized, or tracked by Git:

- `Qwen3-VL-4B-Instruct.Q4_K_M.gguf`
- `Qwen3-VL-4B-Instruct.F16-mmproj.gguf`

`.gitignore` excludes `*.gguf`, `.env`, environments, cache, temporary files, and logs.

## Install and configure

Use Python 3.11+ in this folder:

```powershell
cd ai/qari_ocr
python -m venv .venv
.venv\Scripts\Activate.ps1
pip install -r requirements.txt
Copy-Item .env.example .env
```

On Linux GPU servers, replace activation with `source .venv/bin/activate` and use `cp .env.example .env`.

Set `LLAMA_SERVER_BIN` in `.env` to the manually installed `llama-server` executable. The scripts intentionally do not install or download llama.cpp. Before startup, verify the binary supports the supplied Qwen3-VL multimodal model, for example:

```powershell
& $env:LLAMA_SERVER_BIN --help
```

Key values in `.env` are model paths relative to this folder, API/model-server addresses, GPU layers, thread counts, parallelism, and multimodal-projector offload. Absolute model paths are also supported. No source edit is needed to move environments.

## Start persistent inference

The baseline used for the Tesla T4 is preserved: `-ngl 99`, `-c 4096`, `--no-mmproj-offload`, `-t 4`, `-tb 4`, `--parallel 1`, host `127.0.0.1`, port `8081`. The context size is configurable with `QARI_CONTEXT_SIZE`. On machines with limited RAM/VRAM, reduce `QARI_GPU_LAYERS` (use `0` for CPU-only inference).

Windows, terminal 1:

```powershell
.\scripts\start_model_server.ps1
```

Linux, terminal 1:

```sh
chmod +x scripts/*.sh
./scripts/start_model_server.sh
```

Check model readiness with `curl http://127.0.0.1:8081/v1/models`. The API is intentionally a separate process; terminal 2 starts it with:

```powershell
.\scripts\start_api.ps1
```

```sh
./scripts/start_api.sh
```

The example configuration uses port `8000`. On this repository's local setup, use
`API_PORT=8001` because the existing backend uses `8000`; Swagger is then at
`http://127.0.0.1:8001/docs`.

## API

- `GET /` — service liveness message.
- `GET /health` — FastAPI liveness; it does not claim the model is ready.
- `GET /ready` — verifies `llama-server /v1/models`; returns 503 if unavailable.
- `POST /recognize` — `multipart/form-data`, field `image`; accepts JPEG, PNG, and WEBP.

`word` contains the recognized text without Arabic diacritic marks. `harakat` contains the same
base text with best-effort tashkeel. If the image OCR pass returns no diacritics, the service
makes a second text-only request to the already-running llama-server model. The proposed output
is accepted only if its base letters, word order, and punctuation still match `word`; otherwise
the API safely returns the unvocalized text. This second request adds latency. Predicted
diacritics can be wrong for ambiguous words, so use `word` as the faithful OCR form and treat
`harakat` as a linguistic prediction. `harakat_status` is `vocalized` when diacritics were
accepted, `no_diacritics` when no valid diacritics were produced, and `fallback_unvocalized`
when the model changed the base text and the API fell back to `word`.

The response is:

```json
{"word":"كتاب","harakat":"كِتاب","harakat_status":"vocalized","confidence":0.95,"latency_sec":1.84}
```

`latency_sec` is total model HTTP inference time, including the optional second pass. `confidence` is the model-provided OCR value constrained to 0–1; it is not a calibrated probability and does not measure diacritization accuracy.

Example request:

```sh
curl -F "image=@arabic.jpg" http://127.0.0.1:8001/recognize
```

Uploads are validated for size, media type, non-empty content, and decodability. Invalid files return 400/415, model-server absence 503, inference timeout 504, and malformed model output 502. Internal paths and tracebacks are never returned to clients.

## Existing backend hand-off

No file in `backend/` was changed. Its current OCR client calls `POST {ML_SERVICE_URL}/predict`, while the QARI public contract required by this service is `/recognize`. To permit a later configuration-only hand-off, this service includes a hidden `/predict` adapter returning the existing backend fields `harakat`, `confidence`, and `word_raw`.

When the team is ready, set the existing backend's `ML_SERVICE_URL` to this service's base URL. On one laptop, the backend already uses `:8000`; set this service's `API_PORT=8001` in its own `.env`, run it on `:8001`, then set backend `ML_SERVICE_URL=http://127.0.0.1:8001`. This is documentation only, not an integration change.

## Hardware configuration

The T4 baseline is not a performance promise for an RTX 3050 Laptop (4 GB). On that laptop, reduce `QARI_GPU_LAYERS` gradually if VRAM allocation fails; leave the OCR pipeline, 300×300 preprocessing, prompt, model, projector, temperature `0.1`, and `max_tokens=128` unchanged. `QARI_MMPROJ_OFFLOAD=false` retains the tested no-mmproj-offload baseline.

The validated local configuration uses `QARI_GPU_LAYERS=8`, `API_PORT=8001`, and the same model files. It returned HTTP 200 for the provided Arabic test images; its warm-request benchmark was approximately 2.77 seconds total API latency. This is a local observation, not a production or Tesla T4 claim.

For a Linux GPU server, install a CUDA-enabled llama.cpp binary compatible with Qwen3-VL, copy the same two GGUF files, and override only `.env` values such as absolute model paths and GPU layer count. The API and OCR pipeline remain identical.

## Tests and benchmark

All unit/API tests mock inference and need neither models nor GPU:

```powershell
pytest -q
```

The benchmark is deliberately live-only and refuses to create dummy timings. With both services running and a real Arabic input:

```powershell
python tests/benchmark.py path\to\arabic.jpg --url http://127.0.0.1:8001 --requests 5
```

It reports first-request and warm-request total API latency, model inference latency, FastAPI overhead, average, median, and range. To measure model startup/readiness as well, record `time.perf_counter()` immediately before launching `llama-server` and pass that value as `--server-started-at`. Do not compare mock test results with the Colab Tesla T4 result (~1.84 seconds).

## Troubleshooting

- **Model files missing:** copy both GGUF files manually to `models/`; startup scripts stop with a configuration message.
- **`/ready` is 503:** confirm llama-server is running and `curl http://127.0.0.1:8081/v1/models` succeeds.
- **CUDA/VRAM failure:** lower `QARI_GPU_LAYERS`; do not replace or re-quantize the model to accommodate 4 GB VRAM.
- **Port already in use:** retain llama-server on `8081`; use `API_PORT=8001` locally when the existing backend occupies `8000`.
