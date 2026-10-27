# Next Jobsdesk dan Kebutuhan Setup AI — ScanArab

Tanggal pembaruan: 18 Oktober 2026
Status saat ini: QARI-OCR, NLLB-200, dan backend orchestration sudah berjalan lokal.

## Prioritas pekerjaan berikutnya

### P0 — sebelum demo/integrasi Android

| Jobsdesk | Owner yang sesuai | Output / kriteria selesai |
|---|---|---|
| Validasi Android end-to-end | Android + backend | Aplikasi mengirim multipart image ke backend, menampilkan `word_raw`, `harakat`, translation, error, dan loading state. |
| Tangani respons HTTP 207 | Android | OCR tetap ditampilkan; translation failure ditampilkan sebagai status, bukan teks kosong yang dianggap sukses. |
| Konfigurasi deployment | Backend/DevOps | Hostname service yang saling dapat dijangkau; jangan gunakan `127.0.0.1` bila proses berada pada container/host berbeda. |
| Smoke test setelah deploy | AI + backend | `/ready`, `/api/v1/health`, dan satu request image cache-miss tercatat berhasil. |

### P1 — kualitas dan validasi model

| Jobsdesk | Owner yang sesuai | Output / kriteria selesai |
|---|---|---|
| Review manual NLLB 50 sampel | Arabic/translation reviewer | Isi label semantic; laporkan accuracy dan coverage tanpa menyamakan exact match dengan makna. |
| Robustness QARI | AI/ML | Uji blur, rotasi, perspektif, low-light, crop, dan font cetak; simpan CER/WER per kondisi. |
| Analisis error QARI | AI/ML | Klasifikasi salah OCR: karakter serupa, diakritik, potongan teks, angka, dan frasa panjang. |
| Analisis error NLLB | AI/ML + reviewer | Daftar kata yang perlu context/manual fallback; jangan menambah context buatan ke OCR otomatis. |
| Evaluasi dataset lebih representatif | AI/ML | Dataset berisi input kamera ScanArab, bukan hanya teks cetak bersih. |

### P2 — produksi dan dokumentasi

| Jobsdesk | Owner yang sesuai | Output / kriteria selesai |
|---|---|---|
| Model card | AI/ML | Tujuan model, data evaluasi, metrik, hardware, risiko, keterbatasan, dan penggunaan yang tidak didukung. |
| Benchmark report | AI/ML | Latency cold/warm, memory, success/failure count, serta versi model dan perangkat. |
| Observability | Backend/DevOps | Request ID, latency per upstream, status upstream, dan log tanpa gambar/teks sensitif berlebihan. |
| Security review | Backend/DevOps | Service AI tidak diekspos publik tanpa kontrol, env secret tidak di-commit, upload limit dan MIME validation aktif. |
| Deployment runbook | Team | Cara start, stop, health check, rollback, dan recovery service QARI/NLLB. |

## Kebutuhan unduhan dan instalasi

### Wajib untuk menjalankan QARI-OCR

| Item | Cara mendapatkannya | Disimpan / diinstal di | Git |
|---|---|---|---|
| Python 3.11+ | Python resmi | Sistem / virtual environment | Jangan commit |
| Python packages QARI | `pip install -r ai/qari_ocr/requirements.txt` | `ai/qari_ocr/.venv/` | Ignore |
| llama.cpp CUDA Windows x64 | Release resmi llama.cpp | Di luar repo, contoh `D:/tools/llama.cpp/` | Jangan commit |
| DLL CUDA bawaan release | Satu paket dengan `llama-server.exe` | Folder llama.cpp yang sama | Jangan commit |
| Qwen3-VL Q4 GGUF | Penyimpanan bersama tim | `ai/qari_ocr/models/` | Ignore |
| Qwen3-VL mmproj GGUF | Penyimpanan bersama tim | `ai/qari_ocr/models/` | Ignore |

Model QARI yang dibutuhkan:

```text
Qwen3-VL-4B-Instruct.Q4_K_M.gguf
Qwen3-VL-4B-Instruct.F16-mmproj.gguf
```

### Wajib untuk menjalankan NLLB-200 lokal

| Item | Cara mendapatkannya | Disimpan / diinstal di | Git |
|---|---|---|---|
| Python packages NLLB | `pip install -r ai/nllb_translation/requirements.txt` | `ai/nllb_translation/.venv/` | Ignore |
| Model `facebook/nllb-200-distilled-600M` | Hugging Face download script / cache lokal | `ai/nllb_translation/models/nllb-200-distilled-600M/` | Ignore |

NLLB menjalankan CPU persistent inference; tidak perlu CUDA untuk konfigurasi lokal saat ini.

### Opsional: evaluasi QARI

| Item | Kegunaan | Catatan |
|---|---|---|
| `arabic_ocr_printed_v1.tar` dari `medyas/arabic-ocr-printed-500k` | Menyiapkan 50 sampel CER/WER | Sekitar 3.87 GB; unduh hanya jika melakukan evaluasi. Script hanya mengekstrak 50 gambar terpilih. |
| Paket evaluasi QARI | `pip install -r ai/qari_ocr/evaluation/requirements.txt` | Install di environment yang dipakai evaluator. |

### Backend lokal untuk pengujian saja

| Item | Kegunaan | Catatan |
|---|---|---|
| Python packages backend | `pip install -r backend/requirements.txt` | Dibutuhkan untuk backend FastAPI. |
| SQLite | `DATABASE_URL=sqlite:///./scanarab_local.db` | Cukup untuk smoke test lokal; file `.db` tidak boleh di-commit. |
| PostgreSQL | Deployment/team environment | Direkomendasikan untuk data riwayat, statistik, dan kerja tim; Docker tidak wajib. |

## Konfigurasi port lokal terverifikasi

```text
llama-server   127.0.0.1:8081
QARI-OCR       127.0.0.1:8000
NLLB-200       127.0.0.1:8002
Backend        127.0.0.1:8001
```

Nilai ini hanya untuk satu laptop. Untuk Docker, VM, atau server terpisah, ganti URL backend
menjadi hostname/IP yang bisa dijangkau proses tujuan.

## Aturan sebelum commit/push

- Tambahkan source, tests, scripts, `README`, dan contoh konfigurasi.
- Jangan menambahkan `.env`, `.venv/`, `models/`, GGUF, binary llama.cpp, dataset mentah,
  hasil evaluasi lokal, log, atau `scanarab_local.db`.
- Jalankan unit tests yang relevan dan `git diff --check`.
- Tinjau `git status` sebelum staging karena `ai/nllb_translation/` sebelumnya masih untracked.
