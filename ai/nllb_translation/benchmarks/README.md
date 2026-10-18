# Local NLLB benchmark

This benchmark is opt-in. It does not download model weights and should only be run after
the model is manually present in `../models/nllb-200-distilled-600M` (or a path passed to
`--model-path`).

```powershell
..\.venv\Scripts\python.exe benchmark_local.py
```

It records actual startup time, the first inference, warm inference summary, approximate
process RSS when `psutil` is available, and every translated output. Add `--http-url
http://127.0.0.1:8002/translate` only when the local API is already running; this adds a
separate HTTP latency measurement. Results are written to `benchmarks/results/`, which is
ignored by Git.

CPU results vary substantially by processor, RAM pressure, and installed PyTorch build.
Do not report a performance figure until this script has completed with the real model.
