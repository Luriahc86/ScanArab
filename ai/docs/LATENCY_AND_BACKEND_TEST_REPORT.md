# Laporan Latency, Arsitektur AI, dan Pengujian Backend — ScanArab

Tanggal pembaruan: 24 Oktober 2026

Dokumen ini merangkum implementasi dan pengujian lokal yang telah dijalankan. Latency adalah observasi pada laptop pengujian, bukan janji untuk deployment. Exact match bukan semantic accuracy.

## Arsitektur

```text
Android / Swagger -> Backend ScanArab :8001
                         |                         |
                  QARI-OCR :8000              NLLB-200 :8002
                         |                         |
            llama-server :8081 persistent    model lokal persistent CPU
                         |
                 Qwen3-VL GGUF + mmproj
```

Backend hanya mengorkestrasi HTTP dan tidak memuat model. Endpoint Android tetap `POST /api/v1/recognize`. Backend meneruskan `word` dari QARI ke NLLB, serta mempertahankan `word_raw` dan `harakat` pada respons.

## Solusi latency

### QARI-OCR

- `llama-server` persistent memuat dua GGUF sekali saat startup; model tidak di-reload untuk setiap gambar.
- FastAPI QARI hanya meneruskan gambar ke model server yang sudah hidup.
- Laptop uji memakai RTX 3050 Laptop GPU 4 GB dan `QARI_GPU_LAYERS=8`, agar sebagian layer berada di GPU tanpa mengganti model, prompt, atau preprocessing produksi.
- Backend membedakan HTTP round-trip QARI (`meta.latency.ocr_http_sec`) dan latency inference yang dilaporkan QARI.

### NLLB-200

- NLLB yang dipakai adalah **`facebook/nllb-200-distilled-600M` lokal pada CPU**, bukan Hugging Face Inference Provider saat mode lokal aktif.
- Dengan `NLLB_BACKEND=local`, tokenizer dan model dimuat sekali per proses melalui FastAPI lifespan; request berikutnya memakai model yang sama di memori dengan `torch.inference_mode()`.
- `NLLB_TRANSLATION_URL=http://127.0.0.1:8002` membuat backend memakai service lokal dan tidak mengirim teks ke Hugging Face.
- Generation lock mencegah generation CPU paralel saling memperebutkan sumber daya.
- Produksi memakai greedy (`num_beams=1`) dan `max_new_tokens=32`; eksperimen beam lebih lambat tanpa peningkatan agregat.

### Backend dan cache

- Backend mencari vocabulary cache sebelum NLLB. Jika `source_cached: true`, request translation tidak dilakukan.
- `meta.latency` memisahkan waktu backend, HTTP OCR/NLLB, serta latency inference masing-masing service.
- Jika OCR sukses tetapi NLLB gagal, backend mengembalikan HTTP `207 partial_success` dengan hasil OCR asli, jadi OCR tidak perlu diulang.

## Hasil test dan benchmark

### QARI-OCR: evaluasi 50 gambar

Dataset memakai validation split `medyas/arabic-ocr-printed-500k`, `logical_gt`, seed 42, dan scope 1–3 kata.

| Metrik | Hasil |
|---|---:|
| Total sampel / request berhasil | 50 / 49 |
| Corpus CER | 20.77% |
| Corpus WER | 44.66% |
| Exact match | 38.78% dari request berhasil |
| Rata-rata latency | 5.14 detik |
| Median latency | 5.04 detik |

Eksperimen preprocessing terpisah:

| Konfigurasi | Berhasil | CER | WER | Exact match | Keputusan |
|---|---:|---:|---:|---:|---|
| Baseline | 50/50 | 17.41% | 44.44% | 34% | Dipertahankan |
| Autocontrast | 50/50 | 17.52% | 45.19% | 36% | Tidak dipakai |
| Contrast 1.3 | 50/50 | 20.57% | 50.37% | 30% | Tidak dipakai |

Baseline dipertahankan karena CER dan WER keduanya lebih baik. Hasil QARI lokal masih di bawah target playbook dan kesalahan menonjol pada frasa panjang, angka yang menempel, serta sebagian tanda baca.

### NLLB-200: benchmark CPU persistent

| Metrik | Hasil |
|---|---:|
| Startup model/service | 4.2159 detik |
| Request pertama | 0.5300 detik |
| Rata-rata warm request | 0.3098 detik |
| Median warm request | 0.3175 detik |
| Rentang warm request | 0.2584–0.3918 detik |
| Perkiraan RSS proses | 2.91 GB |

Evaluasi 50 kosakata/frasa memisahkan raw dan normalized exact match. Normalisasi memakai Unicode NFC, casefold, whitespace, dan tanda baca terminal; normalized match bukan semantic accuracy.

| Input | Raw exact match | Normalized exact match | Rata-rata HTTP latency |
|---|---:|---:|---:|
| Arabic plain | 0/50 | 30/50 (60%) | 0.3859 detik |
| Arabic berharakat | 0/50 | 27/50 (54%) | 0.3908 detik |

Perbandingan decoding menggunakan latency inference internal:

| Input | Greedy | Beam 2 | Beam 4 | Rekomendasi |
|---|---:|---:|---:|---|
| Plain | 60%, 0.3778 dtk | 56%, 0.5656 dtk | 58%, 0.6172 dtk | Greedy |
| Berharakat | 54%, 0.4009 dtk | 46%, 0.5863 dtk | 46%, 0.6385 dtk | Greedy |

Eksperimen context pada tujuh kata ambigu meningkatkan normalized match pada sebagian kasus, tetapi juga menghasilkan regresi. Context tidak ditambahkan otomatis ke OCR produksi. Label semantic formal masih membutuhkan reviewer Arab–Indonesia.

Uji berpasangan lanjutan dari 50 gambar QARI (24 Oktober 2026) menghasilkan 46 pasangan translasi lengkap: 37 output sama dan 9 berbeda. Hanya 3 keluaran `harakat` memiliki tanda diakritik Unicode, sehingga hasil itu belum cukup untuk menguji dampak harakat terhadap akurasi; corpus juga tidak memiliki referensi terjemahan Indonesia. Rincian ada di [laporan pengujian](TEST_REPORT.md), sedangkan hasil per gambar tersimpan pada artifact lokal `ai/qari_ocr/evaluation/artifacts/paired_diacritics_50/results/`.

Prompt QARI kemudian diperbarui untuk memprediksi tashkīl pada field `harakat`. Run pembanding pada gambar yang sama menghasilkan tanda diakritik pada 16/48 keluaran (sebelumnya 3/48), dengan 48/50 OCR sukses dan 48 pasangan translasi. Dalam 13 pasangan NLLB mengeluarkan teks berbeda, tetapi tanpa referensi Indonesia atau semantic review perubahan ini tidak bisa dinilai sebagai perbaikan kualitas. Backend tetap memakai `word_raw` untuk NLLB sesuai benchmark exact-match sebelumnya; `meta.translation_input_variant` kini menunjukkan `vocabulary_cache` atau `word_raw`.

### Backend: unit, contract, dan end-to-end

| Pemeriksaan | Hasil |
|---|---|
| Backend unit/contract test | **22 passed** |
| QARI `GET /ready` | `ready` |
| NLLB `GET /ready` | `ready`, backend `local`, model dimuat pada CPU |
| Backend `GET /api/v1/health` | API, database, OCR, dan translation `ready` |
| `011.jpg` | `باب` → `Pintu`; cache hit, jadi NLLB tidak dipanggil |
| `051.jpg` | OCR `شباب`, cache miss, `translation_status: translated`; rantai QARI → NLLB berhasil |

Pada request cache-miss `051.jpg`, latency total sekitar 4.64 detik: backend processing 0.008 detik, OCR HTTP 1.47 detik, dan NLLB HTTP 3.16 detik. NLLB melaporkan inference 2.72 detik. Terjemahan `شباب` menjadi `Dia` tidak tepat untuk makna umum; hal ini menunjukkan keterbatasan kualitas NLLB pada kata terisolasi, bukan kegagalan integrasi.

## Cara menjalankan dan mengetes backend

### Konfigurasi `backend/.env`

Jangan commit file ini.

```dotenv
QARI_OCR_URL=http://127.0.0.1:8000
QARI_OCR_TIMEOUT_SEC=30
NLLB_TRANSLATION_URL=http://127.0.0.1:8002
NLLB_TIMEOUT_SEC=15
```

### Jalankan service

Untuk membuka keempat service sekaligus dari root repository di Windows:

```powershell
.\start_all.ps1
```

Script menyalakan PostgreSQL melalui Docker Compose dan menunggu health check selesai, lalu membuka jendela PowerShell terpisah untuk llama-server QARI, API QARI, NLLB, dan backend. Biarkan jendela tersebut terbuka selama pengujian; tutup untuk menghentikan keempat proses tersebut. PostgreSQL tetap berjalan di Docker.

Jika port suatu service sudah dipakai, launcher menampilkan PID pemakainya dan melewati startup service tersebut untuk mencegah error port bentrok saat dijalankan ulang. Proses yang sudah berjalan tetap aktif; pesan ini tidak menggantikan pemeriksaan health/readiness.

Untuk aplikasi Kotlin, buka **Command Prompt terpisah** di root repository setelah emulator atau HP Android tersambung:

```cmd
run_android.cmd
```

Jika terminal yang digunakan adalah PowerShell (`PS>`), panggil script dengan path relatif. Dari root repository gunakan `.\run_android.cmd`; jika sudah berada di folder `frontend`, gunakan `..\run_android.cmd`.

Script Android membutuhkan ADB dari Android SDK dan satu emulator atau HP yang terhubung lewat USB atau Wireless debugging. Script memakai `adb reverse` agar aplikasi dapat mengakses backend lokal pada port 8001, lalu membangun, memasang, dan membuka aplikasi debug.

Untuk pemakaian HP tanpa ADB, gunakan APK yang dibangun dengan URL IP jaringan laptop. Launcher `start_all.ps1` kini membuka backend pada `0.0.0.0:8001`; backend dapat dijangkau melalui jaringan lokal ketika aturan firewall mengizinkannya. Lihat konfigurasi LAN di [README frontend](../../frontend/README.md). APK dengan URL loopback dari `run_android.cmd` memerlukan ADB dan harus diperbarui ke APK LAN untuk pemakaian tanpa koneksi debugging.

Alternatif menjalankan setiap service secara manual:

```powershell
# Terminal 1 — llama-server QARI; proses ini blocking, jangan ditutup
cd ai\qari_ocr
.\scripts\start_model_server.ps1

# Terminal 2 — API QARI
cd ai\qari_ocr
.\scripts\start_api.ps1

# Terminal 3 — NLLB lokal CPU
cd ai\nllb_translation
.\scripts\start_api.ps1

# Terminal 4 — backend
cd backend
.\.venv\Scripts\Activate.ps1
uvicorn app.main:app --host 127.0.0.1 --port 8001

http://127.0.0.1:8001/docs
```

Pemetaan port yang diuji: llama-server `8081`, QARI `8000`, NLLB `8002`, dan backend `8001`. Empat terminal diperlukan karena `start_model_server.ps1` berjalan terus selama model server aktif.

### Smoke test readiness

```powershell
curl.exe http://127.0.0.1:8000/ready
curl.exe http://127.0.0.1:8002/ready
curl.exe http://127.0.0.1:8001/api/v1/health
```

### Unit dan contract test backend

```powershell
cd backend
.\.venv\Scripts\python.exe -m pytest tests -q
```

Hasil yang telah dicatat adalah **22 passed**. Test ini memakai mock sehingga tidak memuat model dan tidak menjadi bukti inference end-to-end.

### Request end-to-end

```powershell
curl.exe -X POST "http://127.0.0.1:8001/api/v1/recognize" `
  -F "image=@C:\Users\usera\Downloads\011.jpg" `
  -F "enable_translation=true"
```

Periksa `data.word_raw`, `data.harakat`, `data.translation`, `data.translation_status`, dan `meta.latency`. Untuk membuktikan panggilan NLLB, gunakan kata yang belum masuk cache dan pastikan `source_cached: false` serta latency translation terisi. Bila NLLB gagal sementara OCR sukses, respons yang benar adalah HTTP `207 partial_success`.

## Temuan troubleshooting saat pengujian

### Backend `503 OCR_UNAVAILABLE` / `ConnectError`

Pada 19 Oktober 2026, request `POST /api/v1/recognize` sempat menghasilkan `503` dengan log:

```text
Service ML tidak bisa dihubungi (ConnectError): All connection attempts failed
```

Diagnosis yang dilakukan:

| Pemeriksaan | Hasil saat error | Makna |
|---|---|---|
| `backend/.env` | `QARI_OCR_URL=http://127.0.0.1:8000` | URL backend sudah benar untuk pemetaan lokal. |
| `GET http://127.0.0.1:8000/ready` | Tidak dapat terhubung | API QARI tidak sedang berjalan. |
| `GET http://127.0.0.1:8081/v1/models` | Tidak dapat terhubung | `llama-server` tidak sedang berjalan. |

Kesimpulan: `503` tersebut bukan error Swagger atau backend. Backend memang tidak dapat memanggil OCR karena dua proses QARI belum aktif. Backend tidak perlu direstart; jalankan kembali model server dan API QARI, lalu ulangi request.

```powershell
# Terminal 1 — biarkan tetap hidup setelah model siap
cd ai\qari_ocr
.\scripts\start_model_server.ps1

# Terminal 2 — API QARI
cd ai\qari_ocr
.\scripts\start_api.ps1

# Verifikasi sebelum mengetes backend
curl.exe http://127.0.0.1:8081/v1/models
curl.exe http://127.0.0.1:8000/ready
```

Untuk laptop RTX 3050 4 GB, gunakan `QARI_GPU_LAYERS=8` pada `ai/qari_ocr/.env`. Nilai `99` dapat menyebabkan model server gagal memuat karena keterbatasan VRAM. Jika model server berhenti atau menampilkan error CUDA/VRAM, turunkan jumlah layer secara bertahap; jangan mengganti GGUF, prompt, atau preprocessing.

### Backend `400` saat submit gambar

Status `400` yang muncul sebelum error koneksi adalah jalur validasi terpisah. Pastikan request memakai `multipart/form-data`, field bernama `image`, tipe berkas gambar, serta konten gambar yang dapat dibaca. Gunakan `curl.exe` end-to-end di atas atau pilih berkas JPG/PNG yang valid dari Swagger.

### NLLB tidak tersedia setelah OCR sukses

Jika QARI siap tetapi NLLB `:8002` mati atau timeout, hasil yang diharapkan adalah HTTP `207 partial_success`: OCR tetap tersedia, `translation` kosong, dan `translation_error_code` menjelaskan kegagalan. Android harus menampilkan hasil OCR dan status terjemahan, bukan menganggap scan gagal total.

## Kesimpulan

Latency yang dapat dikendalikan telah dikurangi dengan server/model persistent, NLLB CPU lokal, cache backend, greedy decoding, dan pengukuran per tahap. Tidak ada model yang reload per request dan mode lokal tidak membutuhkan Hugging Face pada request berjalan.

Kualitas belum final: QARI masih perlu robustness testing dan NLLB masih perlu review semantic manusia serta penelitian kata ambigu. Konfigurasi yang direkomendasikan saat ini adalah baseline QARI + greedy NLLB, tanpa menambahkan context buatan pada output OCR.

## Referensi

- [Laporan pengujian lengkap](TEST_REPORT.md)
- [Jobsdesk dan kebutuhan setup](NEXT_STEPS.md)
- [Dokumentasi QARI-OCR](../qari_ocr/README.md)
- [Dokumentasi NLLB-200](../nllb_translation/README.md)
- [Kontrak integrasi backend](../../backend/README.md)
