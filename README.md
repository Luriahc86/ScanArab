# ScanArab

Aplikasi Android untuk belajar kosakata Arab melalui scan, riwayat belajar, dan kuis.
Frontend menggunakan Kotlin/Jetpack Compose; backend menggunakan FastAPI dan SQLAlchemy.

## Struktur

- `frontend/`: aplikasi Android, navigasi, UI, dan klien API.
- `backend/app/`: API, autentikasi, database, bank soal, OCR, dan pengiriman email.
- `backend/tests/`: pemeriksaan backend, hak akses, validasi gambar, dan layanan.
- `ai/qari_ocr/`: layanan OCR serta perangkat evaluasi model.

## Menjalankan

1. Siapkan backend mengikuti [README backend](backend/README.md).
2. Buka folder `frontend` di Android Studio, pilih emulator, lalu Run.
3. Login dengan akun yang tersedia. Admin masuk panel admin; user masuk Beranda.

Workspace lokal sudah memiliki `.env` dan `scanarab.local.db`; jangan ditimpa.
Dari folder `backend`, jalankan:

```powershell
python -m uvicorn app.main:app --host 0.0.0.0 --port 8000
```

Emulator menggunakan `http://10.0.2.2:8000/api/v1/`. Untuk HP fisik pada jaringan
Wi-Fi yang sama, atur `SCANARAB_API_URL` ke alamat laptop. Detail konfigurasi Android
ada di [README frontend](frontend/README.md).

## Fitur

- Register, login, logout, edit nama, ganti kata sandi, dan reset melalui kode email.
- Scan foto, hasil Arab/terjemahan, riwayat, dan statistik kosakata/scan.
- Kuis pilihan ganda dan matching gambar menggunakan bank soal dari admin.
- Admin dapat menambah, melihat, mengedit, dan menghapus soal; akun user hanya lihat/hapus.
- Form matching hanya berisi tulisan Arab dan gambar unggahan.
- Tema terang/gelap dengan bottom bar yang mencakup area navigasi sistem.

Bank soal awal berisi 50 soal pilihan ganda. Batas gabungan kedua jenis adalah 70;
jumlah di bawah 40 diberi penanda. Matching membutuhkan minimal 4 soal bergambar.
Panduan akun dan manajemen soal ada di [ADMIN.md](backend/ADMIN.md).

## Layanan eksternal

- OCR asli memerlukan layanan ML. Jika `ML_SERVICE_URL` kosong, hasil scan berupa
  contoh dan ditandai pada layar hasil; contoh tersebut tetap tersimpan ke riwayat.
- Reset lewat email memerlukan SMTP. Tanpa konfigurasi, aplikasi menampilkan pesan
  bahwa layanan email belum tersedia.
- Build release memerlukan alamat backend HTTPS serta signing untuk distribusi.

Tidak ada tombol perpindahan peran atau endpoint akses tanpa login. Hak admin
selalu diperiksa oleh backend.
