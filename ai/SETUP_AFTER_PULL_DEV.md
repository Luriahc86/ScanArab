# Checklist setelah pull branch `DEV`

Panduan ini menjelaskan kebutuhan untuk menjalankan ScanArab AI secara lokal di Windows. Source code ada di Git; model, binary llama.cpp, virtual environment, `.env`, dan database lokal tidak ikut di Git.

## 1. Prasyarat komputer

- Git dan Windows x64.
- Python **3.11** disarankan. QARI meminta Python 3.11+, sedangkan PyTorch/NLLB mungkin belum tersedia untuk semua versi Python terbaru.
- NVIDIA driver dan GPU NVIDIA untuk menjalankan QARI dengan konfigurasi CUDA. CUDA Toolkit/`nvcc` tidak diperlukan bila memakai binary llama.cpp CUDA yang sudah dikompilasi.
- PostgreSQL lokal, atau Docker jika ingin menjalankan database melalui `backend/docker-compose.yml`.
- Ruang disk kosong beberapa GB untuk model QARI; tambahan beberapa GB jika model NLLB lokal nanti digunakan.

### Tautan unduhan

- [Python untuk Windows](https://www.python.org/downloads/windows/) — pasang Python 3.11.
- [llama.cpp releases](https://github.com/ggml-org/llama.cpp/releases/) — untuk RTX NVIDIA Windows x64, ambil **dua asset dari release yang sama**: paket utama `Windows x64 (CUDA 13)` yang berisi `llama-server.exe`, dan paket pendamping `CUDA 13.4 DLLs` (`cudart-llama-...zip`).
- [Model QARI di Google Drive tim](https://drive.google.com/drive/folders/1ZUsOwyO33vnDd2nN79e50UzbvV8a5Hcv?usp=sharing) — berisi dua file GGUF yang disebut di bawah.
- [NVIDIA driver](https://www.nvidia.com/Download/index.aspx) — diperlukan bila memakai GPU NVIDIA.
- [PostgreSQL untuk Windows](https://www.postgresql.org/download/windows/) — Docker bersifat opsional jika PostgreSQL dipasang langsung.
- [NLLB-200 model card](https://huggingface.co/facebook/nllb-200-distilled-600M) — model lokal yang direncanakan untuk service NLLB.
- [Hugging Face access tokens](https://huggingface.co/settings/tokens) — opsional, untuk backend pada branch ini yang memanggil provider Hugging Face.
- [PyTorch install selector](https://pytorch.org/get-started/locally/) — rujukan dependency PyTorch saat source NLLB lokal tersedia.

## 2. QARI-OCR: dependency dan model

### Install Python packages

```powershell
cd ai\qari_ocr
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
Copy-Item .env.example .env
```

### Download secara terpisah

1. Dari [halaman releases resmi](https://github.com/ggml-org/llama.cpp/releases/), download paket utama **Windows x64 (CUDA 13)** yang berisi program llama.cpp. Download juga asset **CUDA 13.4 DLLs** yang terhubung di release yang sama. Jika hanya mengunduh file `cudart-llama-...zip`, isinya hanya DLL dan belum ada `llama-server.exe`.
2. Buat folder lokal di luar repository, misalnya `D:\tools\llama.cpp\`, lalu ekstrak isi **kedua ZIP ke folder yang sama**. Pastikan `llama-server.exe` dan DLL seperti `cublas64_*.dll`, `cublasLt64_*.dll`, serta `cudart64_*.dll` berada langsung di folder itu.
3. Minta salinan dua model QARI dari penyimpanan bersama tim (tautannya ada di [panduan setup QARI](qari_ocr/TEAM_SETUP.md)):
   - `Qwen3-VL-4B-Instruct.Q4_K_M.gguf`
   - `Qwen3-VL-4B-Instruct.F16-mmproj.gguf`
4. Letakkan kedua file di `ai/qari_ocr/models/`. Jangan commit model atau binary ke GitHub.

### Konfigurasi dan jalankan

Isi `ai/qari_ocr/.env` lokal. Contoh laptop yang memakai backend di port `8001`:

```dotenv
LLAMA_SERVER_BIN=D:/tools/llama.cpp/llama-server.exe
LLAMA_SERVER_URL=http://127.0.0.1:8081
API_HOST=127.0.0.1
API_PORT=8000
QARI_GPU_LAYERS=8
QARI_THREADS=4
QARI_THREADS_BATCH=4
QARI_PARALLEL=1
QARI_MMPROJ_OFFLOAD=false
```

Sesuaikan `QARI_GPU_LAYERS` dengan VRAM komputer. Jalankan dua terminal PowerShell dari `ai/qari_ocr`:

```powershell
# Terminal QARI 1: muat model persistent; biarkan terminal tetap hidup
.\scripts\start_model_server.ps1

# Terminal QARI 2: API OCR
.\scripts\start_api.ps1
```

Verifikasi `http://127.0.0.1:8081/v1/models` dan `http://127.0.0.1:8000/ready`. Swagger QARI ada di `http://127.0.0.1:8000/docs`.

## 3. Backend dan database

```powershell
# Buka terminal baru di root ScanArab, lalu:
cd backend
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
Copy-Item .env.example .env
```

Siapkan database PostgreSQL dan isi `DATABASE_URL` serta `SECRET_KEY` pada `backend/.env`. Untuk PostgreSQL lokal, gunakan port, nama database, user, dan password yang benar di komputer masing-masing. Buat secret key dengan:

```powershell
python -c "import secrets; print(secrets.token_urlsafe(48))"
```

Untuk menghubungkan backend ke QARI lokal, set ini di `backend/.env`:

```dotenv
QARI_OCR_URL=http://127.0.0.1:8000
QARI_OCR_TIMEOUT_SEC=30
```

Backend memakai QARI `POST /recognize` dan readiness `GET /ready`. Biarkan llama-server dan QARI API tetap menyala, lalu jalankan backend di terminal terpisah pada port `8001`:

```powershell
# Terminal backend, dari folder backend:
.\.venv\Scripts\Activate.ps1
uvicorn app.main:app --host 127.0.0.1 --port 8001
```

Verifikasi `http://127.0.0.1:8001/api/v1/health` dan buka Swagger backend di `http://127.0.0.1:8001/docs`.

## 4. Service NLLB-200 lokal (CPU)

Source service NLLB lokal ada di `ai/nllb_translation/` dan berjalan terpisah dari backend pada port `8002`. Model `facebook/nllb-200-distilled-600M` dan virtual environment tetap harus disiapkan pada setiap komputer; keduanya tidak masuk Git.

```powershell
cd ai\nllb_translation
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
Copy-Item .env.example .env
```

Di `ai/nllb_translation/.env`, pilih model lokal dan device CPU:

```dotenv
NLLB_BACKEND=local
NLLB_DEVICE=cpu
NLLB_MODEL_PATH=models/nllb-200-distilled-600M
```

Unduh model secara eksplisit:

```powershell
.\.venv\Scripts\python.exe scripts\download_model.py
```

Lalu jalankan service di terminal tersendiri:

```powershell
.\scripts\start_api.ps1
```

Pastikan `http://127.0.0.1:8002/ready` menunjukkan model siap sebelum menguji translasi. Jangan commit model dalam folder `models/`.

Agar backend memakai service NLLB lokal, isi `backend/.env`:

```dotenv
NLLB_TRANSLATION_URL=http://127.0.0.1:8002
NLLB_TIMEOUT_SEC=15
```

Jika URL itu kosong, backend menggunakan fallback kamus dan provider Hugging Face bila token tersedia.

## 5. Jalankan seluruh stack lokal

Pastikan PostgreSQL berjalan, lalu buka empat terminal:

1. `ai/qari_ocr`: `scripts/start_model_server.ps1` — persistent llama-server, port `8081`.
2. `ai/qari_ocr`: `scripts/start_api.ps1` — QARI API, port `8000`.
3. `ai/nllb_translation`: `scripts/start_api.ps1` — NLLB API, port `8002`.
4. `backend`: `uvicorn app.main:app --host 127.0.0.1 --port 8001`.

Pastikan `backend/.env` memiliki `QARI_OCR_URL=http://127.0.0.1:8000` dan `NLLB_TRANSLATION_URL=http://127.0.0.1:8002`. Uji readiness pada QARI `/ready`, NLLB `/ready`, dan backend `/api/v1/health`; Swagger backend tersedia di `http://127.0.0.1:8001/docs`.

## 6. Yang tidak boleh dimasukkan ke commit

- `.env`, `.venv/`, secret/token, database lokal seperti `backend/scanarab_local.db`.
- Model `.gguf`, model Transformers NLLB, binary `llama-server.exe`, dan DLL CUDA.
- Raw dataset, hasil eksperimen lokal, benchmark mentah, cache, serta file log.

Sebelum membuat PR, jalankan unit tests sesuai README masing-masing service dan pastikan status Git hanya berisi source, test, script, konfigurasi contoh, dan dokumentasi yang memang ingin dibagikan.
