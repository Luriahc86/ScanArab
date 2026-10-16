# Setup QARI-OCR untuk AI/ML Engineer

Panduan ini untuk anggota tim yang baru clone repository dan ingin menjalankan QARI-OCR secara lokal. Repository hanya berisi source code. Model GGUF, binary llama.cpp, virtual environment, konfigurasi `.env`, serta hasil evaluasi sengaja tidak disimpan di Git.

## Yang diperlukan

- Windows x64, Python 3.11 atau lebih baru, dan Git.
- NVIDIA driver terbaru jika akan memakai GPU. CUDA Toolkit dan `nvcc` tidak wajib saat memakai binary llama.cpp yang sudah dikompilasi.
- Binary `llama-server.exe` yang cocok dengan perangkat. Untuk laptop Windows x64 dengan GPU NVIDIA, ambil paket **Windows x64 (CUDA)** dari [llama.cpp releases](https://github.com/ggml-org/llama.cpp/releases).
- Dua model dari penyimpanan bersama tim (minta tautan dari project lead):
  - `Qwen3-VL-4B-Instruct.Q4_K_M.gguf`
  - `Qwen3-VL-4B-Instruct.F16-mmproj.gguf`

Jangan upload binary, model, atau `.env` ke GitHub.

## 1. Clone dan buat environment

```powershell
git clone <URL-REPOSITORY-TEAM>
cd ScanArab\ai\qari_ocr
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
Copy-Item .env.example .env
```

Jika PowerShell menolak aktivasi virtual environment, jalankan sekali pada terminal tersebut:

```powershell
Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
```

Lalu aktifkan `.venv` lagi.

## 2. Pasang llama.cpp di luar repository

Ekstrak paket release ke lokasi lokal, misalnya:

```text
D:\tools\llama.cpp\
├── llama-server.exe
├── cublas64_*.dll
├── cublasLt64_*.dll
└── cudart64_*.dll
```

Jangan hanya menyalin file DLL. `llama-server.exe` dan DLL bawaan paket harus tetap berada di folder hasil ekstrak yang sama.

## 3. Salin model lokal

Salin dua file GGUF dari penyimpanan bersama tim ke:

```text
https://drive.google.com/drive/folders/1ZUsOwyO33vnDd2nN79e50UzbvV8a5Hcv?usp=sharing
ScanArab\ai\qari_ocr\models\
├── Qwen3-VL-4B-Instruct.Q4_K_M.gguf
└── Qwen3-VL-4B-Instruct.F16-mmproj.gguf
```

Verifikasi nama file dan ukurannya sebelum menjalankan layanan:

```powershell
Get-Item .\models\*.gguf | Select-Object Name,Length
```

## 4. Konfigurasi `.env`

Buka `.env` lokal dan set minimal berikut. Contoh ini untuk laptop RTX 3050 4 GB yang memakai backend lokal di port `8000`:

```env
LLAMA_SERVER_BIN=D:/tools/llama.cpp/llama-server.exe
LLAMA_SERVER_URL=http://127.0.0.1:8081
API_HOST=127.0.0.1
API_PORT=8001
QARI_GPU_LAYERS=8
QARI_THREADS=4
QARI_THREADS_BATCH=4
QARI_PARALLEL=1
QARI_MMPROJ_OFFLOAD=false
```

Untuk GPU dengan VRAM berbeda, mulai dari nilai `QARI_GPU_LAYERS` yang konservatif lalu naikkan hanya jika server stabil. Jangan mengubah model, prompt, atau parameter lain saat melakukan reproduksi baseline tim.

## 5. Jalankan layanan

Buka dua terminal PowerShell di folder `ScanArab\ai\qari_ocr`.

Terminal 1, jalankan model persistent:

```powershell
.\scripts\start_model_server.ps1
```

Tunggu hingga model selesai dimuat. Terminal ini harus tetap terbuka.

Terminal 2, jalankan FastAPI:

```powershell
.\scripts\start_api.ps1
```

## 6. Verifikasi

Pastikan model server dan API tersedia:

```powershell
Invoke-WebRequest http://127.0.0.1:8081/v1/models -UseBasicParsing
Invoke-WebRequest http://127.0.0.1:8001/ready -UseBasicParsing
```

Status `200` pada `/ready` berarti FastAPI dapat menjangkau model persistent. Swagger tersedia di `http://127.0.0.1:8001/docs`.

## 7. Jalankan test kode

Test unit tidak memerlukan model atau GPU:

```powershell
.\.venv\Scripts\python.exe -m pytest -q
```

Untuk benchmark CER/WER, baca [evaluation/README.md](evaluation/README.md). Evaluasi live sengaja membutuhkan flag `--confirm-live-run` dan tidak boleh dijalankan tanpa persetujuan tim.

## Troubleshooting singkat

| Masalah | Periksa |
|---|---|
| `llama-server.exe` tidak ditemukan | Nilai `LLAMA_SERVER_BIN` di `.env` dan apakah file EXE berada satu folder dengan DLL CUDA. |
| `/ready` memberi `503` | Jalankan terminal model terlebih dahulu dan cek `http://127.0.0.1:8081/v1/models`. |
| Kehabisan VRAM | Turunkan `QARI_GPU_LAYERS`, lalu restart model server. |
| Port `8000` sedang dipakai | Gunakan `API_PORT=8001` untuk QARI seperti contoh di atas. |
| Respons `502` dari OCR | Pastikan kedua GGUF benar, server model masih aktif, lalu ulangi satu request. |

## Aturan kolaborasi

- Commit hanya source code, dokumentasi, dan test.
- Jangan commit `.env`, `.venv/`, `models/`, binary llama.cpp, atau `evaluation/artifacts/`.
- Jika konfigurasi lokal berubah, perbarui `.env` sendiri; jangan mengubah `.env.example` kecuali konfigurasi standar tim memang berubah.
- Catat GPU, `QARI_GPU_LAYERS`, dan hasil benchmark saat membandingkan performa antar mesin.
