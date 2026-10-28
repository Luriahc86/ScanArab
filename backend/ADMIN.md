# Admin ScanArab

Aplikasi menggunakan login normal. Sesi yang tersimpan diverifikasi melalui
`/auth/me`; token dari jalur akses sementara yang lama tidak berlaku lagi.

Login admin membuka panel Android dengan dua menu: Manajemen Soal dan Manajemen Akun.
User biasa tetap masuk ke Home. Backend memeriksa peran di setiap permintaan admin;
registrasi publik tidak dapat membuat akun admin.

## Bank soal dan gambar

- Database baru mendapat 50 soal kosakata pilihan ganda (Arab, arti, transliterasi).
- Manajemen Soal memiliki tab Pilihan Ganda dan Matching Gambar. Setiap soal punya
  `quiz_type`: `multiple_choice` atau `matching_image`. Tab yang dipilih menentukan jenis
  soal saat tambah/edit.
- Batas 70 dan target 40 berlaku untuk total kedua jenis, bukan per jenis.
- Admin bisa melihat, menambah, mengedit, dan menghapus soal. Maksimum 70 soal;
  jumlah di bawah target 40 ditandai di panel tanpa menghalangi penghapusan.
- Pilihan jawaban pengecoh dibuat otomatis dari bank soal pilihan ganda.
- Form Matching Gambar hanya berisi tulisan Arab dan pemilih gambar. Tidak meminta
  arti Indonesia, transliterasi, atau opsi jawaban. Simpan mengunggah gambar yang
  dipilih; bila upload gagal, form tetap terbuka untuk dicoba lagi tanpa duplikasi.
- Gambar maksimal 5 MB (JPEG/PNG/WebP).
  Server memvalidasi, memperkecil, dan menyimpan JPEG di database.
- Kuis pilihan ganda mengambil soal terbaru dari server. Kuis mencocokkan mengambil
  soal berjenis matching yang memiliki gambar; minimal 4 soal siap diperlukan.
  Soal matching tanpa gambar tetap terlihat di admin untuk dilengkapi.
- Jawaban matching memakai `question_type=matching_image` dan `selected_answer`
  berupa ID gambar yang dipilih (string). Server menilai identitas pasangan, bukan
  arti atau transliterasi. Tidak ada gambar contoh
  yang otomatis diambil dari internet.
- Perubahan berlaku ketika user memuat kuis berikutnya. Soal yang sudah tampil
  tidak diperbarui secara langsung; submit dinilai berdasarkan data server saat itu.
- Penghapusan soal tidak menghapus riwayat nilai yang telah tersimpan.
- Seed hanya berjalan saat tabel bank soal pertama kali dibuat. Soal yang sengaja
  dihapus tidak muncul kembali saat restart.

## Akun

Admin hanya dapat melihat dan menghapus akun user. Tidak tersedia tambah/edit akun
pada UI maupun API admin (POST/PUT ditolak dengan 405). Pendaftaran dan perubahan
profil pribadi tetap melalui alur autentikasi pengguna. Akun admin dilindungi dari
penghapusan. Hapus akun mencabut sesi serta menghapus riwayat scan dan jawaban kuisnya.

Provisioning dua akun yang disepakati dilakukan secara eksplisit:

```powershell
# Dari backend/, dengan DATABASE_URL dan SECRET_KEY di .env.
$env:SCANARAB_ADMIN_PASSWORD = '<password admin>'
$env:SCANARAB_GUEST_PASSWORD = '<password user>'
python -m app.db.provision_accounts
Remove-Item Env:SCANARAB_ADMIN_PASSWORD,Env:SCANARAB_GUEST_PASSWORD
```

Email: `ScanArabService11@gmail.com` (admin) dan `ScanArabGuest11@gmail.com` (user).
Provisioning dapat diulang tanpa mengganti password akun yang sudah ada. Akun
dengan peran yang berbeda menyebabkan proses berhenti tanpa mengubah data.
Password disimpan sebagai hash bcrypt; tidak dimasukkan ke source code/APK.

Workspace pengembangan ini telah disiapkan dengan `.env` lokal dan database
SQLite `backend/scanarab.local.db`, keduanya diabaikan Git. Akun yang dibuat di
database lokal tidak otomatis tersedia di server lain; jalankan provisioning pada
database deployment bila memakai backend lain.

```powershell
# Dari backend/
python -m uvicorn app.main:app --host 0.0.0.0 --port 8000
```

APK debug menggunakan `http://10.0.2.2:8000/api/v1/` untuk emulator. Untuk HP fisik,
build dengan `-PSCANARAB_API_URL=http://<IP-laptop>:8000/api/v1/`.

## API

- `GET/POST /api/v1/admin/questions`
- `GET/PUT/DELETE /api/v1/admin/questions/{id}`
- `POST/DELETE /api/v1/admin/questions/{id}/image` (`multipart`, field `image`)
- `GET /api/v1/admin/accounts`
- `GET/DELETE /api/v1/admin/accounts/{id}`
- `GET /api/v1/quiz/matching` untuk user login/sesi tamu
- `GET /api/v1/admin-images/{id}` untuk menampilkan gambar pembelajaran publik

Migrasi startup menambahkan kolom `users.is_admin` pada database lama dan membuat
tabel `questions`. Seluruh akun lama tetap user biasa. Untuk bank soal lama,
kolom `quiz_type` ditambahkan dengan nilai awal `multiple_choice` tanpa menghapus
soal/gambar. Admin dapat memindahkan soal ke Matching Gambar lewat edit jenis kuis.

## Validasi

```powershell
$env:DATABASE_URL = 'sqlite:///:memory:'
$env:RATE_LIMIT_ENABLED = 'false'
python -m pytest tests -q
```

Gunakan database in-memory untuk pengujian agar database pengembangan tetap utuh.
Tes admin mencakup pembatasan peran, perlindungan admin, CRUD, invalidasi sesi,
validasi gambar, batas 70 soal, dan penilaian jawaban dari data admin.

## Ringkasan belajar

Beranda menampilkan satu kartu hijau kosakata dipelajari selebar area ringkasan,
jumlah Scan hari ini dari statistik scan, dan aktivitas mingguan. Tidak ada target
harian, progress bar kuis, atau kartu merah jumlah jawaban kuis. Area navigation bar
sistem mengikuti bottom bar pada layar yang memilikinya; pada login, warnanya
mengikuti latar layar (krem pada tema terang).

Profil hanya menampilkan jumlah kosakata pada ringkasan. Statistik menampilkan
Kosa Kata, Total Scan, dan Aktivitas Mingguan, tanpa kartu Soal Quiz/Jawaban.
Bottom bar memiliki satu latar yang mencakup area gesture sistem; border bawah
dan divider navigation bar dihapus pada tema terang maupun gelap.
