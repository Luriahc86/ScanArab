# 🖥️ MufradatAR Backend Service

Backend REST API untuk aplikasi MufradatAR/SiARAB berbasis **FastAPI** + **PostgreSQL**.
OCR teks Arab dijalankan oleh **service ML terpisah** (model buatan tim ML, butuh GPU),
terjemahan memakai kamus server lalu **NLLB-200**.

```
HP --foto--> backend (/recognize) --foto--> service ML (/predict) --teks Arab--> backend --JSON--> HP
```

---

## 📜 Kontrak API (Swagger)

- Jalankan server, lalu buka `http://localhost:8000/docs`. Bagian atas halaman menjelaskan
  bentuk respons, cara login/tamu, dan **daftar lengkap kode error**.
- Versi file ada di [`openapi.json`](openapi.json) (bisa dibuka di https://editor.swagger.io).
  Perbarui setiap kali endpoint berubah:
  ```bash
  python -c "import json; from app.main import app; json.dump(app.openapi(), open('openapi.json','w',encoding='utf-8'), ensure_ascii=False, indent=2)"
  ```
- Kontrak backend ↔ service ML ada di komentar atas `app/services/ocr_service.py`.

### Catatan untuk tim lain di dalam kode
Cari penanda komentar berikut:

| Penanda | Untuk siapa |
|---|---|
| `[FE]` | Tim Android: cara memanggil endpoint dan error yang wajib ditangani |
| `[ML]` | Tim ML: kontrak `/predict` & `/health`, preprocessing, cara deploy |
| `[NEXT]` | Pekerjaan backend berikutnya / keputusan yang masih menunggu |

```bash
grep -rn "\[FE\]" app      # ganti FE dengan ML atau NEXT
```

### Daftar endpoint (`/api/v1`)

| Endpoint | Fungsi | Status |
|---|---|---|
| `GET /health` | Status server, database, service ML | ✅ |
| `POST /auth/register`, `/auth/login`, `/auth/logout` | Akun & sesi login | ✅ |
| `GET /auth/me`, `PUT /auth/profile` | Profil | ✅ |
| `POST /auth/change-password`, `/auth/forgot-password`, `/auth/reset-password` | Password | ✅ (email belum terkirim sungguhan) |
| `POST /session`, `GET /session/{id}` | Sesi tamu | ✅ |
| `POST /recognize` | Scan foto → teks Arab + arti | ⚠️ mock sampai service ML siap |
| `POST /translate` | Terjemah teks Arab | ✅ |
| `GET /history`, `GET/DELETE /history/{id}` | Riwayat scan | ✅ |
| `GET /vocabulary`, `GET /vocabulary/{id}` | Kamus kosakata | ✅ |
| `GET /quiz/vocab`, `POST /quiz/submit`, `GET /quiz/summary` | Kuis pilihan ganda (soal dari bank soal admin) | ✅ |
| `GET /quiz/matching`, `POST /quiz/matching/submit` | Kuis Matching Kata-Gambar | ✅ |
| `GET/POST /admin/questions`, `GET/PATCH/DELETE /admin/questions/{id}`, `PUT /admin/questions/{id}/image` | Bank soal admin (maks 70, target 40) | ✅ gambar disimpan di `UPLOAD_DIR`, disajikan di `/uploads/...` |
| `GET /stats/me` | Statistik belajar mingguan | ✅ |
| Bookmark | Menunggu keputusan FE | ⏳ lihat `endpoints/bookmark.py` |

---

## 🚀 Cara Menjalankan (Local Development)

```bash
# 1. Database
cp .env.example .env          # lalu isi nilainya
docker compose up -d db

# 2. Virtual environment & dependensi
python -m venv .venv
.venv\Scripts\activate        # Linux/macOS: source .venv/bin/activate
pip install -r requirements.txt

# 3. Server (tabel dan kamus awal dibuat otomatis saat pertama jalan)
uvicorn app.main:app --reload --port 8000
```

Biarkan `ML_SERVICE_URL` kosong untuk mode tiruan: `/recognize` mengembalikan kata acak
dari kamus contoh dan `/health` melaporkan `ocr_engine: "mock"`.

---

## Integrasi AI lokal: QARI-OCR + NLLB-200

Endpoint Android tetap **`POST /api/v1/recognize`** dengan `multipart/form-data` field
`image`; backend menjadi orkestrator dan tidak memuat bobot model. Saat URL di bawah
diisi, urutannya adalah `Android -> backend -> QARI /recognize -> NLLB /translate -> backend`.

Tambahkan ke `backend/.env` (jangan commit file tersebut):

```dotenv
QARI_OCR_URL=http://127.0.0.1:8000
QARI_OCR_TIMEOUT_SEC=30
NLLB_TRANSLATION_URL=http://127.0.0.1:8002
NLLB_TIMEOUT_SEC=15
```

`QARI_OCR_URL` menang atas `ML_SERVICE_URL`. Jika `NLLB_TRANSLATION_URL` diisi, backend
tidak mengirim request terjemahan ke Hugging Face. `127.0.0.1` hanya benar jika backend
dan kedua service berada pada network namespace yang sama; gunakan hostname Docker atau
IP host yang dapat dijangkau untuk deployment terpisah.

### Menjalankan lokal

QARI dan backend sama-sama secara default memakai port 8000, sehingga tidak dapat
berjalan bersamaan pada host yang sama. Pilih salah satu pemetaan berikut:

- QARI di `8000`, jalankan backend pada `8001`.
- Backend di `8000`, ubah `API_PORT` QARI ke `8001` lalu set `QARI_OCR_URL=http://127.0.0.1:8001`.

```powershell
# terminal 1: llama-server QARI (blocking; biarkan terminal ini hidup)
cd ai\qari_ocr
.\scripts\start_model_server.ps1

# terminal 2: API QARI (ubah API_PORT jika memilih opsi kedua)
cd ai\qari_ocr
.\scripts\start_api.ps1

# terminal 3: NLLB
cd ai\nllb_translation
.\scripts\start_api.ps1

# terminal 4: backend; contoh saat QARI memakai 8000
cd backend
.\.venv\Scripts\Activate.ps1
uvicorn app.main:app --host 127.0.0.1 --port 8001
```

Lalu jalankan satu request nyata (ganti path gambar dan port backend bila perlu):

```powershell
curl.exe -X POST "http://127.0.0.1:8001/api/v1/recognize" -F "image=@C:\path\to\arabic.jpg"
```

QARI menerima multipart `image` JPEG/PNG/WEBP dan membalas `word`, `harakat`,
`confidence`, serta `latency_sec`. NLLB menerima JSON dengan `text`, `src_lang=arb_Arab`,
`tgt_lang=ind_Latn`, lalu membalas `translated_text` dan `latency_sec`.

Respons backend sukses mempertahankan field lama `word_raw`, `harakat`, `translation`,
dan `confidence_score`, serta menambahkan `harakat_status`, `translation_status`,
`translation_error_code`, dan `meta.latency`. `harakat_status` menjelaskan apakah tashkīl
berhasil diprediksi, tidak tersedia, atau di-fallback karena model mengubah huruf dasar.
`meta.translation_input_variant` menunjukkan apakah arti berasal dari `vocabulary_cache` atau
NLLB menerima `word_raw`. Untuk saat ini NLLB tetap memakai baseline `word_raw`; uji 50 sampel
belum membuktikan input bertashkīl lebih akurat secara semantik. `meta.latency` memisahkan
round-trip HTTP dari latency inferensi yang dilaporkan masing-masing service; jangan
menjumlahkan benchmark lama sebagai latency E2E.

Jika OCR berhasil tetapi NLLB tidak tersedia, timeout, atau memberi respons tidak valid,
backend mengembalikan **HTTP 207** dengan `status: "partial_success"`, data OCR asli,
`translation: ""`, dan kode kegagalan pada `translation_error_code`. OCR kosong tetap
berhenti sebagai `422 NO_ARABIC_TEXT` dan tidak pernah diterjemahkan. Respons 4xx untuk
gambar invalid/terlalu besar serta 503/504 untuk OCR mengikuti katalog error yang sama.

Tes di `backend/tests/test_ai_orchestration.py` memakai mock service; tes tersebut tidak
memuat model dan bukan bukti E2E. Jalankan real request di atas hanya setelah QARI dan
NLLB melaporkan `/ready`.

---

## 🐳 Menjalankan dengan Docker

```bash
docker build -t mufradatar-backend .
docker run -p 8000:8000 --env-file .env mufradatar-backend
```
