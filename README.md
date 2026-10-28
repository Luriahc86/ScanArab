# ScanArab

**ScanArab** adalah aplikasi Android untuk belajar kosakata (*mufradat*) bahasa Arab. Pengguna memotret
benda atau tulisan Arab dengan kamera, lalu aplikasi menampilkan teks Arab yang dikenali beserta artinya
dalam Bahasa Indonesia. Hasil scan tersimpan di riwayat dan bisa dipakai untuk latihan kuis.

```
HP (Android) --foto--> Backend (/recognize) --foto--> Service ML (/predict)
                                                           |
HP <-------- JSON (teks Arab + arti) <------ Backend <-----+ teks Arab
```

---

## Daftar Isi

- [Fitur](#fitur)
- [Struktur Repositori](#struktur-repositori)
- [Teknologi](#teknologi)
- [Prasyarat](#prasyarat)
- [Menjalankan Backend](#menjalankan-backend)
- [Menjalankan Aplikasi Android](#menjalankan-aplikasi-android)
- [Dokumentasi API](#dokumentasi-api)
- [Konfigurasi `.env`](#konfigurasi-env)
- [Troubleshooting](#troubleshooting)
- [Alur Kerja Git](#alur-kerja-git)

---

## Fitur

| Fitur | Keterangan |
|---|---|
| Scan kamera | Ambil foto dengan CameraX, pratinjau, lalu kirim untuk dikenali |
| Pengenalan teks Arab | OCR oleh service ML terpisah (mode *mock* tersedia selama service ML belum siap) |
| Terjemahan | Kamus internal server, cadangan ke model NLLB-200 (HuggingFace) |
| Akun & mode tamu | Register, login, logout, lupa/ganti password, atau pakai sebagai tamu |
| Riwayat | Daftar hasil scan, detail, dan hapus |
| Kuis | Pilihan ganda dan mencocokkan kata dengan gambar |
| Statistik | Ringkasan aktivitas belajar mingguan |
| Profil | Edit profil, bantuan, dan tentang aplikasi |

---

## Struktur Repositori

```
ScanArab/
├── backend/                 # REST API (FastAPI + PostgreSQL)
│   ├── app/
│   │   ├── api/v1/endpoints # auth, session, recognize, translate, history, vocabulary, quiz, stats
│   │   ├── core/            # config, database, security, error, rate limiter, logging
│   │   ├── crud/            # akses database
│   │   ├── db/              # schema.sql, seed kamus awal
│   │   ├── models/          # model SQLAlchemy
│   │   ├── schemas/         # skema Pydantic (request/response)
│   │   ├── services/        # OCR, terjemahan, pengolahan gambar
│   │   └── main.py          # titik masuk aplikasi
│   ├── .env.example
│   ├── docker-compose.yml   # database PostgreSQL lokal
│   ├── Dockerfile
│   ├── openapi.json         # kontrak API (Swagger)
│   └── requirements.txt
├── frontend/                # Aplikasi Android (Kotlin + Jetpack Compose)
│   ├── app/src/main/java/com/example/siarab/
│   │   ├── navigation/      # navigasi antar layar
│   │   └── ui/              # splash, auth, home, scan, history, quiz, statistics, profile, theme
│   ├── build.gradle.kts
│   └── settings.gradle.kts
└── README.md
```

---

## Teknologi

**Backend**
- Python 3.11, FastAPI, Uvicorn
- PostgreSQL 16 (via Docker), SQLAlchemy 2
- JWT (PyJWT) + bcrypt untuk autentikasi
- SlowAPI (rate limit), Loguru (logging)
- Pillow, OpenCV (pra-pemrosesan gambar), HTTPX

**Frontend (Android)**
- Kotlin, Jetpack Compose, Material 3
- CameraX 1.3.1, Navigation Compose
- Min SDK 24, Target/Compile SDK 37
- Android Gradle Plugin 9.3.2, Gradle 9.5.0, JDK 25 (toolchain otomatis)

---

## Prasyarat

| Kebutuhan | Untuk | Catatan |
|---|---|---|
| [Git](https://git-scm.com/) | Semua | |
| [Python 3.11+](https://www.python.org/downloads/) | Backend | Centang *Add Python to PATH* saat instalasi di Windows |
| [Docker Desktop](https://www.docker.com/products/docker-desktop/) | Backend | Untuk menjalankan PostgreSQL |
| [Android Studio](https://developer.android.com/studio) versi terbaru | Frontend | Harus mendukung AGP 9.3 dan SDK 37 |
| HP Android (USB debugging aktif) atau Emulator | Frontend | Perlu kamera untuk fitur scan |

Clone repositori:

```bash
git clone https://github.com/Luriahc86/ScanArab.git
cd ScanArab
```

---

## Menjalankan Backend

Semua perintah dijalankan dari folder `backend/`.

```bash
cd backend
```

### 1. Siapkan file `.env`

```bash
# Windows (PowerShell)
copy .env.example .env
# Linux / macOS
cp .env.example .env
```

Buka `.env`, lalu isi minimal nilai berikut:

```env
POSTGRES_USER=scanarab
POSTGRES_PASSWORD=ganti_dengan_password_kuat
POSTGRES_DB=mufradatar_db
POSTGRES_PORT=5433
DATABASE_URL=postgresql://scanarab:ganti_dengan_password_kuat@localhost:5433/mufradatar_db
SECRET_KEY=<hasil perintah di bawah>
```

Buat `SECRET_KEY`:

```bash
python -c "import secrets; print(secrets.token_urlsafe(48))"
```

> File `.env` **jangan di-commit**. Port database sengaja `5433` agar tidak bentrok dengan PostgreSQL
> bawaan yang biasanya memakai `5432`.

### 2. Jalankan database

Pastikan Docker Desktop sudah berjalan, lalu:

```bash
docker compose up -d db
docker compose ps          # tunggu sampai status "healthy"
```

### 3. Buat virtual environment dan pasang dependensi

```bash
python -m venv .venv

# Aktifkan:
.venv\Scripts\activate          # Windows (PowerShell / CMD)
source .venv/bin/activate       # Linux / macOS / Git Bash

pip install -r requirements.txt
```

> Jika PowerShell menolak menjalankan `activate`, jalankan sekali:
> `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`

### 4. Jalankan server

```bash
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

Saat pertama kali jalan, tabel database dan kamus awal dibuat otomatis. Cek di browser:

- Health check: <http://localhost:8000/api/v1/health>
- Swagger UI: <http://localhost:8000/docs>
- ReDoc: <http://localhost:8000/redoc>

`--host 0.0.0.0` diperlukan supaya HP di jaringan Wi-Fi yang sama bisa mengakses backend lewat IP laptop.

### Mode tiruan (mock) OCR

Jika `ML_SERVICE_URL` dikosongkan, endpoint `/recognize` mengembalikan kata acak dari kamus contoh dan
`/health` melaporkan `ocr_engine: "mock"`. Mode ini dipakai untuk pengembangan frontend sebelum service ML siap.
Kontrak antara backend dan service ML dijelaskan di [backend/app/services/ocr_service.py](backend/app/services/ocr_service.py).

### Alternatif: jalankan backend dengan Docker

```bash
docker build -t scanarab-backend .
docker run -p 8000:8000 --env-file .env scanarab-backend
```

> Saat backend berjalan di dalam container, `localhost` di `DATABASE_URL` menunjuk ke container itu sendiri.
> Ganti host database menjadi `host.docker.internal` (Windows/macOS) agar bisa terhubung ke PostgreSQL di Docker Compose.

### Menghentikan

```bash
# Hentikan server: Ctrl + C
docker compose down        # hentikan database (data tetap tersimpan di volume)
docker compose down -v     # hentikan dan HAPUS seluruh data database
```

---

## Menjalankan Aplikasi Android

### 1. Buka proyek di Android Studio

Repositori ini berbentuk monorepo, jadi **buka folder `frontend/`, bukan root repositori**.

1. Buka Android Studio, pilih **File → Open...**
2. Pilih folder `ScanArab/frontend`, klik **OK**.
3. Tunggu **Gradle Sync** selesai. Gradle wrapper dan JDK toolchain akan diunduh otomatis pada sinkronisasi pertama (butuh internet).
4. Jika diminta, pasang **Android SDK Platform 37** lewat **Tools → SDK Manager**.

### 2. Jalankan di perangkat

**HP fisik**
1. Aktifkan *Developer options* (ketuk *Build number* 7 kali di Pengaturan → Tentang ponsel).
2. Aktifkan **USB debugging**, sambungkan HP ke laptop, izinkan saat muncul dialog.
3. Pilih perangkat di toolbar Android Studio, lalu klik **Run ▶** (`Shift + F10`).

**Emulator**
1. Buka **Device Manager → Create Device**, pilih perangkat dan system image (API 24 ke atas).
2. Jalankan emulator, lalu klik **Run ▶**.

Izinkan akses kamera saat aplikasi memintanya.

### 3. Build lewat command line (opsional)

Dari folder `frontend/`:

```bash
# Windows
gradlew.bat assembleDebug
gradlew.bat installDebug      # pasang ke perangkat yang terhubung

# Linux / macOS
./gradlew assembleDebug
./gradlew installDebug
```

APK hasil build ada di `frontend/app/build/outputs/apk/debug/app-debug.apk`.

### 4. Menghubungkan aplikasi ke backend

Alamat backend yang dipakai aplikasi bergantung pada perangkatnya:

| Perangkat | Base URL |
|---|---|
| Emulator Android | `http://10.0.2.2:8000/api/v1/` |
| HP fisik (Wi-Fi sama dengan laptop) | `http://<IP-laptop>:8000/api/v1/` (cek IP dengan `ipconfig`) |
| Server/VPS | `https://<domain>/api/v1/` |

Untuk koneksi `http://` (bukan HTTPS) selama pengembangan, Android memerlukan izin *cleartext traffic*
(`android:usesCleartextTraffic="true"` atau *network security config*) dan permission
`android.permission.INTERNET` di `AndroidManifest.xml`.

> Catatan: integrasi jaringan ke backend belum terpasang di versi aplikasi saat ini; sebagian layar
> masih memakai data contoh. Panduan memanggil setiap endpoint ditandai komentar `[FE]` di kode backend.

---

## Dokumentasi API

- Swagger UI lengkap (bentuk respons, autentikasi, daftar kode error): <http://localhost:8000/docs>
- File kontrak: [backend/openapi.json](backend/openapi.json) (bisa dibuka di <https://editor.swagger.io>)

Semua endpoint berawalan `/api/v1`:

| Endpoint | Fungsi | Status |
|---|---|---|
| `GET /health` | Status server, database, service ML | ✅ |
| `POST /auth/register`, `/auth/login`, `/auth/logout` | Akun dan sesi login | ✅ |
| `GET /auth/me`, `PUT /auth/profile` | Profil pengguna | ✅ |
| `POST /auth/change-password`, `/auth/forgot-password`, `/auth/reset-password` | Kelola password | ✅ (email belum terkirim sungguhan) |
| `POST /session`, `GET /session/{id}` | Sesi tamu | ✅ |
| `POST /recognize` | Foto → teks Arab + arti | ⚠️ mock sampai service ML siap |
| `POST /translate` | Terjemahkan teks Arab | ✅ |
| `GET /history`, `GET /history/{id}`, `DELETE /history/{id}` | Riwayat scan | ✅ |
| `GET /vocabulary`, `GET /vocabulary/{id}` | Kamus kosakata | ✅ |
| `GET /quiz/vocab`, `POST /quiz/submit`, `GET /quiz/summary` | Kuis | ✅ |
| `GET /stats/me` | Statistik belajar mingguan | ✅ |
| Bookmark | Menunggu keputusan tim FE | ⏳ |

Perbarui `openapi.json` setiap kali endpoint berubah (jalankan dari folder `backend/` dengan venv aktif):

```bash
python -c "import json; from app.main import app; json.dump(app.openapi(), open('openapi.json','w',encoding='utf-8'), ensure_ascii=False, indent=2)"
```

### Penanda komentar untuk tiap tim

| Penanda | Untuk |
|---|---|
| `[FE]` | Tim Android: cara memanggil endpoint dan error yang wajib ditangani |
| `[ML]` | Tim ML: kontrak `/predict` dan `/health`, preprocessing, deploy |
| `[NEXT]` | Pekerjaan backend berikutnya |

```bash
grep -rn "\[FE\]" backend/app
```

---

## Konfigurasi `.env`

Daftar lengkap ada di [backend/.env.example](backend/.env.example). Yang paling penting:

| Variabel | Wajib | Keterangan |
|---|---|---|
| `DATABASE_URL` | Ya | `postgresql://<user>:<sandi>@localhost:5433/<db>` |
| `POSTGRES_USER`, `POSTGRES_PASSWORD`, `POSTGRES_DB`, `POSTGRES_PORT` | Ya | Dipakai `docker-compose.yml` untuk membuat database |
| `SECRET_KEY` | Ya | Kunci JWT. Jika kosong, semua token login hangus setiap server restart |
| `ML_SERVICE_URL` | Tidak | URL service OCR. Kosong = mode mock |
| `ML_API_KEY` | Jika ML publik | Kunci bersama backend ↔ service ML |
| `HF_API_TOKEN` | Tidak | Token HuggingFace untuk terjemahan NLLB-200 |
| `RATE_LIMIT_ENABLED` | Tidak | `true` secara default; matikan hanya untuk pengujian otomatis |
| `MAX_UPLOAD_MB` | Tidak | Batas ukuran foto (default 5 MB) |
| `TIMEZONE_OFFSET_HOURS` | Tidak | Zona waktu statistik (WIB=7, WITA=8, WIT=9) |
| `RESET_TOKEN_IN_RESPONSE` | Tidak | Biarkan `false` demi keamanan akun |

---

## Troubleshooting

| Masalah | Solusi |
|---|---|
| `Database belum siap` di log backend | Pastikan `docker compose ps` menunjukkan `healthy` dan `DATABASE_URL` cocok dengan isi `POSTGRES_*` |
| `port is already allocated` saat `docker compose up` | Ganti `POSTGRES_PORT` di `.env` (dan port di `DATABASE_URL`) |
| `ModuleNotFoundError` | Virtual environment belum aktif; jalankan `activate` lalu `pip install -r requirements.txt` |
| Token login hilang setelah restart | `SECRET_KEY` belum diisi di `.env` |
| HP tidak bisa mengakses backend | Jalankan Uvicorn dengan `--host 0.0.0.0`, pastikan satu Wi-Fi, izinkan port 8000 di Windows Firewall |
| Gradle Sync gagal | Pastikan membuka folder `frontend/`, Android Studio versi terbaru, dan koneksi internet aktif; coba **File → Invalidate Caches** |
| `SDK Platform 37 not found` | Pasang lewat **Tools → SDK Manager** |

---

## Alur Kerja Git

- `main`: versi stabil
- `DEV`: integrasi pengembangan
- Buat branch fitur dari `DEV` (contoh: `nama/fitur-x`), lalu ajukan Pull Request ke `DEV`.

```bash
git checkout DEV
git pull
git checkout -b nama/fitur-x
# ... kerjakan, commit ...
git push -u origin nama/fitur-x
```
