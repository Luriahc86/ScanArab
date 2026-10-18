---
title: ScanArab Backend
emoji: 📖
colorFrom: green
colorTo: blue
sdk: gradio
sdk_version: 5.9.1
python_version: "3.11"
app_file: hf_space.py
pinned: false
---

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
| `GET /quiz/vocab`, `POST /quiz/submit`, `GET /quiz/summary` | Kuis pilihan ganda | ✅ |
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

## 🐳 Menjalankan dengan Docker

```bash
docker build -t mufradatar-backend .
docker run -p 8000:8000 --env-file .env mufradatar-backend
```
