# ScanArab AI Services

Folder ini berisi service AI yang dijalankan sebagai proses terpisah. Backend hanya
mengorkestrasi request HTTP; tidak ada model yang dimuat di dalam backend.

```
ai/
├── qari_ocr/              # OCR Arab: FastAPI -> persistent llama-server
│   ├── docs/              # setup anggota tim dan status proyek
│   ├── evaluation/        # kode CER/WER, dataset lokal, dan hasil lokal
│   ├── models/            # GGUF lokal, tidak pernah di-commit
│   ├── scripts/           # launcher Windows/Linux
│   └── tests/             # unit/API tests
└── nllb_translation/      # terjemahan Arab -> Indonesia: FastAPI -> NLLB-200
    ├── benchmarks/        # benchmark latency lokal
    ├── evaluation/        # eksperimen kualitas dan review manual
    ├── models/            # model lokal, tidak pernah di-commit
    ├── scripts/           # launcher Windows/Linux
    └── tests/             # unit/API tests
```

## Local service map

| Service | Default local port | Readiness | Main documentation |
|---|---:|---|---|
| QARI-OCR | 8000 | `GET /ready` | [qari_ocr/README.md](qari_ocr/README.md) |
| NLLB-200 | 8002 | `GET /ready` | [nllb_translation/README.md](nllb_translation/README.md) |
| Backend orchestrator | 8001 when QARI uses 8000 | `GET /api/v1/health` | [../backend/README.md](../backend/README.md) |

For a local end-to-end run: start the persistent QARI model server, QARI API, NLLB API,
then the backend. The request path is `Android -> backend -> QARI-OCR -> NLLB-200 -> backend`.

For setup steps after pulling the `DEV` branch, including required packages, local model files,
and the four-terminal local stack, see [SETUP_AFTER_PULL_DEV.md](SETUP_AFTER_PULL_DEV.md).

## Repository hygiene

- Commit source, tests, scripts, configuration examples, and documentation only.
- Never commit `.env`, `.venv`, model files, llama.cpp binaries, generated datasets, or raw benchmark results.
- Keep production runtime code separate from `evaluation/`; experiments must not change service defaults.

Shared documentation: [latency and backend test report](docs/LATENCY_AND_BACKEND_TEST_REPORT.md),
[test report](docs/TEST_REPORT.md), and [next jobsdesk](docs/NEXT_STEPS.md).
