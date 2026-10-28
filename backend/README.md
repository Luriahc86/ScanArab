# ScanArab Backend

FastAPI, SQLAlchemy, PostgreSQL/SQLite. Seluruh API aplikasi berada di `/api/v1`.

## Menjalankan

Workspace yang sudah memiliki `.env` dan `scanarab.local.db` tidak perlu dibuat ulang.
Untuk instalasi baru, salin `.env.example` ke `.env`, isi `DATABASE_URL`, dan buat
`SECRET_KEY` dengan `python -c "import secrets; print(secrets.token_urlsafe(48))"`.
Gunakan SQLite untuk lokal atau PostgreSQL dari `docker-compose.yml`.

```powershell
# Dari backend/
python -m pip install -r requirements.txt
python -m uvicorn app.main:app --host 0.0.0.0 --port 8000
```

Tabel dan bank soal awal disiapkan saat startup. Jangan commit `.env` atau database
lokal. Akun admin/user dibuat melalui provisioning yang dijelaskan di [ADMIN.md](ADMIN.md).

- Health: `http://localhost:8000/api/v1/health`.
- Swagger: `http://localhost:8000/docs`.
- Kontrak API tersimpan: [openapi.json](openapi.json).

## Struktur

- `api/`: endpoint dan pemeriksaan sesi/hak akses.
- `schemas/`, `models/`: kontrak data dan tabel database.
- `crud/`, `db/`: operasi database, migrasi startup, seed, dan provisioning.
- `services/`: OCR, terjemahan, gambar, dan SMTP.
- `core/`, `utils/`: konfigurasi, keamanan, penanganan error, dan utilitas.
- `tests/`: pemeriksaan regresi backend menggunakan database terisolasi.

## OCR dan email

OCR asli belum dikonfigurasi di workspace lokal. `ML_SERVICE_URL` kosong menghasilkan
contoh bertanda `ocr_mode=mock`. Untuk layanan asli, isi URL, `ML_PREDICT_PATH=/predict`,
`ML_HEALTH_PATH=/ready`, dan `ML_API_KEY` bila diperlukan. Model serta proses inferensi
harus berjalan terlebih dahulu. Kegagalan layanan yang dikonfigurasi menghasilkan
error, bukan penggantian diam-diam ke hasil contoh. Kontrak ada di `services/ocr_service.py`.

Reset password mengirim kode email. Isi `SMTP_HOST`, `SMTP_PORT`, `SMTP_FROM`,
`SMTP_USERNAME`, dan `SMTP_PASSWORD`. Gunakan STARTTLS port 587 atau SSL port 465
sesuai penyedia. Tanpa SMTP, endpoint mengembalikan `EMAIL_UNAVAILABLE` (503).
Token tidak dicetak ke log. `RESET_TOKEN_IN_RESPONSE` tetap `false` pada database
pengguna; opsi ini hanya digunakan oleh tes terisolasi.

## Pemeriksaan backend

```powershell
$env:DATABASE_URL = 'sqlite:///:memory:'
$env:RATE_LIMIT_ENABLED = 'false'
python -m pytest tests -q
Remove-Item Env:DATABASE_URL,Env:RATE_LIMIT_ENABLED
```

Perintah ini tidak mengubah database lokal. Perbarui kontrak API setelah perubahan endpoint:

```powershell
python -c "import json; from pathlib import Path; from app.main import app; Path('openapi.json').write_text(json.dumps(app.openapi(), ensure_ascii=False, indent=2), encoding='utf-8')"
```
