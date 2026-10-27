# QARI-OCR independent AI service

Service FastAPI ini menerima satu gambar Arab, menerapkan preprocessing QARI yang tervalidasi, lalu mengirimkannya ke `llama-server` yang sudah persistent. Google Colab hanya dipakai untuk eksperimen/benchmark sebelumnya; bukan dependency runtime.

> Anggota AI/ML baru dapat mengikuti panduan cepat Windows/GPU di [docs/TEAM_SETUP.md](docs/TEAM_SETUP.md).
> Status implementasi dibandingkan playbook dan hasil benchmark lokal ada di [docs/PROGRESS.md](docs/PROGRESS.md).

```
Android -> backend (:8001 locally) -> QARI service (:8000 locally) -> llama-server (:8081) -> QARI-OCR model
```

`llama-server` memuat Qwen3-VL satu kali saat startup. FastAPI tidak pernah memuat model, membuat subprocess, atau menjalankan instance model per request.

## Files and model

```
qari_ocr/
├── main.py                 # routes FastAPI
├── qari_service.py         # preprocessing, inference, parsing
├── config.py               # environment configuration
├── schemas.py              # response models
├── docs/                   # setup anggota tim dan status proyek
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

The baseline used for the Tesla T4 is preserved: `-ngl 99`, `--no-mmproj-offload`, `-t 4`, `-tb 4`, `--parallel 1`, host `127.0.0.1`, port `8081`.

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

The example configuration uses port `8000`. The verified full-stack local layout keeps QARI
on `8000` and runs the backend on `8001`. If a deployment must keep backend on `8000`, set
`API_PORT=8001` for QARI and update `QARI_OCR_URL` in the backend configuration.

## API

- `GET /` — service liveness message.
- `GET /health` — FastAPI liveness; it does not claim the model is ready.
- `GET /ready` — verifies `llama-server /v1/models`; returns 503 if unavailable.
- `POST /recognize` — `multipart/form-data`, field `image`; accepts JPEG, PNG, and WEBP.

The response is:

```json
{"word":"كتاب","harakat":"كِتاب","confidence":0.95,"latency_sec":1.84}
```

`latency_sec` is actual model HTTP inference time, not a benchmark claim. `confidence` is the model-provided value constrained to 0–1; it is not a calibrated probability.

Example request:

```sh
curl -F "image=@arabic.jpg" http://127.0.0.1:8001/recognize
```

Uploads are validated for size, media type, non-empty content, and decodability. Invalid files return 400/415, model-server absence 503, inference timeout 504, and malformed model output 502. Internal paths and tracebacks are never returned to clients.

## Backend integration

The ScanArab backend calls QARI's public `POST /recognize` endpoint over HTTP and uses its
`word`, `harakat`, `confidence`, and `latency_sec` fields. The hidden `/predict` adapter is
kept only for older callers and is not required by the current backend integration.

For the verified local mapping, run QARI on `:8000`, NLLB on `:8002`, and backend on `:8001`.
Set `QARI_OCR_URL=http://127.0.0.1:8000` and `NLLB_TRANSLATION_URL=http://127.0.0.1:8002`
in `backend/.env`. See [../README.md](../README.md) for the AI service map and
[../../backend/README.md](../../backend/README.md) for the end-to-end request contract.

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
