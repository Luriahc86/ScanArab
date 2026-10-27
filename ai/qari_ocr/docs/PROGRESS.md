# Progress QARI-OCR — ScanArab

Status ini mencatat implementasi dan pengujian lokal saat ini. Status “selesai” berarti sudah diuji pada lingkungan lokal yang disebutkan, bukan otomatis sudah lolos deployment, integrasi Android, atau target kualitas playbook.

## Ringkasan status

| Pekerjaan AI | Status | Bukti / catatan |
|---|---|---|
| Setup model QARI-OCR | Selesai lokal | Dua GGUF dimuat oleh llama.cpp pada RTX 3050 Laptop GPU 4 GB. |
| Prompt output JSON | Selesai dasar | Respons `word`, `harakat`, dan `confidence` berhasil diparse oleh service. Eksperimen 3–5 variasi prompt belum dilakukan. |
| Persistent inference / latency | Selesai lokal | `llama-server` memuat model sekali saat startup; FastAPI tidak me-reload model per request. Belum diverifikasi pada Tesla T4. |
| FastAPI `POST /recognize` | Selesai lokal | Endpoint berjalan di `http://127.0.0.1:8001/recognize` dan berhasil memproses gambar. |
| Integrasi kode AI ke repository | Selesai lokal | Service, scripts, tests, evaluasi, README, dan panduan tim tersedia. Backend/frontend tidak diubah. |
| Evaluasi CER/WER 50+ gambar | Selesai baseline | Benchmark Arab-murni 50 gambar: 50/50 request sukses; CER 17.41%, WER 44.44%, Exact Match 34%. |
| Translasi NLLB-200 | Selesai lokal | Service NLLB-200 persistent CPU tersedia di `ai/nllb_translation/` dan diuji melalui backend. |
| Robustness testing | Belum lengkap | Unit test, error handling, dan retry request gagal sudah ada. Uji blur, rotasi, perspektif, font, low-light, dan foto kamera belum dilakukan. |
| Model card & benchmark report | Sebagian selesai | Laporan benchmark lokal disimpan di `evaluation/results/`; model card formal belum dibuat. |
| End-to-end backend | Selesai lokal | Satu gambar Arab melewati backend → QARI-OCR → NLLB-200. Request cache-miss menghasilkan latency OCR dan translation HTTP terpisah. Android client belum diverifikasi. |

## Hasil evaluasi OCR saat ini

Benchmark paling relevan saat ini memakai 50 gambar validation yang dibatasi menjadi 1–3 kata, mengandung teks Arab saja, dan tanpa angka atau huruf Latin. Semua artefak eksperimen bersifat lokal dan di-ignore Git di `evaluation/results/`.

| Konfigurasi input | Request sukses | CER | WER | Exact Match | Keputusan |
|---|---:|---:|---:|---:|---|
| Baseline | 50/50 | **17.41%** | **44.44%** | 34% | Dipertahankan |
| Autocontrast | 50/50 | 17.52% | 45.19% | **36%** | Tidak dipakai |
| Contrast 1.3 | 50/50 | 20.57% | 50.37% | 30% | Tidak dipakai |

Aturan pemilihan preprocessing: kandidat hanya dapat menggantikan baseline bila memakai data dan normalisasi yang sama, seluruh request sukses, serta **CER dan WER keduanya lebih rendah**. Exact Match dan latency hanya tie-breaker.

## Perbandingan dengan acuan playbook

Playbook menyebut benchmark teks Arab cetak dengan CER `0.061` dan WER `0.160` sebagai acuan kemampuan QARI-OCR pada kondisi ideal. Hasil lokal saat ini belum mencapai angka tersebut.

| Metrik | Acuan playbook | Baseline lokal | Status |
|---|---:|---:|---|
| CER | 6.1% | 17.41% | Belum tercapai |
| WER | 16.0% | 44.44% | Belum tercapai |

Angka tidak dapat dibandingkan sebagai klaim model yang sepenuhnya setara karena kondisi dataset dan perangkat lokal berbeda. Hasil lokal harus dilaporkan sebagai baseline ScanArab, bukan klaim bahwa target playbook telah terpenuhi.

## Prioritas berikutnya

1. Uji inference deterministik (`temperature=0.0`) pada benchmark Arab-murni yang sama.
2. Uji 3–5 variasi prompt OCR secara A/B dengan metrik CER/WER yang sama.
3. Lakukan robustness testing pada crop kamera, blur, rotasi, perspektif, dan font Naskh standar.
4. Tentukan fallback atau model OCR Arab khusus bila target kualitas tetap tidak mendekat.
5. Implementasikan translation NLLB-200 dan uji alur end-to-end setelah OCR stabil.

## Reproduksi singkat

Panduan setup anggota tim ada di [TEAM_SETUP.md](TEAM_SETUP.md). Panduan persiapan dataset dan evaluasi ada di [../evaluation/README.md](../evaluation/README.md). Jangan commit model GGUF, binary llama.cpp, `.env`, atau artefak evaluasi lokal.
