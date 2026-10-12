# Catatan FE → Backend: Hasil Wiring API

**Dari:** tim Mobile (frontend Android)
**Branch FE:** `feature/api-wiring`
**Dicek terhadap backend:** `main`, commit `3a7d39f` ("standard error format, real history/quiz/stats endpoints, ML service contract")

Semua layar FE yang datanya **sudah didukung** backend sekarang memanggil API sungguhan. Catatan ini berisi apa saja yang **masih kurang** dari sisi backend atau **perlu keputusan tim**, supaya wiring bisa diselesaikan.

> Cara cepat mencoba: backend `main` bisa dijalankan lokal dengan SQLite untuk testing
> (`DATABASE_URL=sqlite:///./test.db`, tanpa `psycopg2`). Semua alur di bawah sudah dites end-to-end di emulator dengan cara itu.

---

## 1. Yang sudah di-wire FE (sudah jalan, tidak perlu aksi backend)

| Layar FE | Endpoint | Catatan |
|---|---|---|
| Login | `POST /auth/login` | `identifier` = isi kolom Email |
| Register | `POST /auth/register` | lihat poin 2.1 soal `username` |
| Logout | `POST /auth/logout` | token dihapus dari HP apa pun hasilnya |
| Home, Profil (nama, email) | `GET /auth/me` | |
| Edit Profil | `PUT /auth/profile` | hanya `full_name` (lihat 2.6) |
| Ganti Password | `POST /auth/change-password` | token & session_id baru disimpan |
| Lupa Password | `POST /auth/forgot-password` | lihat 2.5 |
| Scan → Processing → Result | `POST /recognize` | timeout 60 dtk; semua `error_code` ditangani |
| Riwayat (+ cari, paging) | `GET /history?page=&limit=20&search=` | foto scan disimpan di HP berdasarkan `scan_id` |
| Detail Riwayat | `GET /history/{id}` | |
| Kuis Pilihan Ganda | `GET /quiz/vocab?limit=10&question_type=arabic_to_indonesian` → `POST /quiz/submit` | |
| Quiz → "Performa Terakhir" | `GET /quiz/summary` (`recent`) | |
| Statistik & Home (kosa kata, total scan, grafik 7 hari, akurasi kuis) | `GET /stats/me` | |

Penanganan umum di FE:
- Header `Authorization: Bearer <token>` otomatis di semua request.
- `401 TOKEN_INVALID` / `AUTH_REQUIRED` → token dihapus, user diarahkan ke Login.
- Logika memakai `error_code`; `message` ditampilkan apa adanya (Toast). `VALIDATION_ERROR` → `errors[0].message`.
- "Dengarkan" memakai TextToSpeech Android (`Locale("ar")`), tidak memanggil backend.
- Endpoint yang **belum dipakai** FE karena belum ada layarnya: `/session` (mode tamu), `/vocabulary`, `/translate`, `DELETE /history/{id}`, `/health`.

---

## 2. Yang dibutuhkan dari backend

### 2.1 Register: `username` wajib, form FE tidak punya kolom username 🟠
- **Kondisi:** form Register FE hanya punya Nama, Email, Kata Sandi, Konfirmasi.
- **Sementara di FE:** username dibuat otomatis dari bagian email sebelum `@` (contoh `kennard.test@...` → `kennard.test`). Kalau `409 USERNAME_TAKEN`, FE mencoba sekali lagi dengan tambahan 4 angka acak.
- **Permintaan:** salah satu:
  - (a) jadikan `username` **opsional** di `RegisterRequest` dan buat otomatis di server (lebih aman dari bentrok), **atau**
  - (b) konfirmasi bahwa cara FE di atas boleh dipakai.

### 2.2 Jumlah kuis yang diselesaikan 🔴
- **Dipakai di:** Home ("Quiz diselesaikan"), Statistik ("Quiz diselesaikan"), Profil ("Quiz Selesai"). Sekarang FE menampilkan **"-"**.
- **Masalah:** `quiz_attempt` disimpan **per jawaban**, tidak ada konsep satu sesi kuis, jadi jumlah kuis selesai tidak bisa dihitung.
- **Usulan:** simpan satu baris per `POST /quiz/submit` (misal tabel `quiz_session`: id, session_id, total, correct, score, created_at), lalu tambahkan:
  ```jsonc
  // GET /stats/me
  "quiz": { "answered": 10, "correct": 3, "accuracy": 30,
            "completed": 1,          // BARU: jumlah kuis selesai (semua waktu)
            "average_score": 30 },   // BARU: rata-rata skor per kuis (lihat 2.4)
  "week": { ..., "quiz_completed": 1 } // BARU: untuk target mingguan (lihat 2.3)
  ```

### 2.3 Target kuis mingguan ("Target quiz minggu ini 3 / 10") 🟠
- Sekarang FE menampilkan **"- / 10"** (angka 10 masih hardcode di FE).
- Butuh `week.quiz_completed` dari 2.2.
- **Perlu keputusan PM:** target tetap 10 untuk semua user, atau bisa diatur user (berarti perlu field/endpoint baru)?

### 2.4 "Rata-rata skor quiz" (layar Statistik) 🟡
- Sekarang FE memakai `quiz.accuracy` (persentase jawaban benar). Nilainya sama dengan rata-rata skor **hanya jika** semua kuis jumlah soalnya sama.
- Kalau 2.2 dibuat, mohon tambahkan `average_score` supaya label di layar akurat.

### 2.5 Lupa / reset password belum tuntas 🔴
- `POST /auth/forgot-password` sudah dipanggil FE dan layar "Email Terkirim!" muncul, **tetapi email belum benar-benar terkirim** (token hanya tercetak di log server, sesuai `[NEXT]` di `notification_service.py`).
- FE **belum punya** layar untuk memasukkan token + password baru (`POST /auth/reset-password`).
- **Perlu keputusan tim:** isi email berupa apa?
  - kode/token yang diketik user di app → FE menambah layar "Masukkan kode & password baru", **atau**
  - link (deep link ke app / halaman web) → perlu skema URL.
- Backend: perlu layanan email (SMTP / penyedia email).

### 2.6 Edit Profil: email & foto profil 🟡
- Form Edit Profil punya kolom **Email** dan tombol **Ganti Foto Profil**, tetapi `PUT /auth/profile` hanya menerima `full_name` dan `username`.
- **Sementara di FE:** kolom email dibuat read-only; tombol ganti foto belum melakukan apa-apa.
- **Perlu keputusan:** apakah ubah email & foto profil masuk scope? Kalau ya, perlu endpoint (ubah email + verifikasi, upload avatar + `avatar_url` di `UserOut`). Kalau tidak, tim desain menghapus elemennya.

### 2.7 Tombol "Simpan" di layar Hasil Scan (pertanyaan di `bookmark.py`) 🟠
- **Jawaban sementara FE:** karena `/recognize` sudah otomatis menyimpan ke riwayat, tombol "Simpan" sekarang hanya menampilkan pesan "Hasil scan sudah tersimpan di Riwayat."
- **Perlu keputusan PM:** kalau maksudnya **kata favorit/bookmark**, mohon lanjutkan rencana kontrak di `bookmark.py` (`POST/GET/DELETE /bookmarks`) dan FE akan menyambungkannya.

### 2.8 Kuis Matching Kata-Gambar 🔴
- Layar Matching masih memakai **data lokal** di FE.
- Sesuai `[NEXT]` di `schemas/quiz.py`: kamus belum punya gambar per kata.
- **Perlu keputusan:** gambar disimpan sebagai aset di app Android, atau kolom `image_url` di `vocab_cache` + endpoint soal matching?
- "Performa Terakhir → Matching" di layar Quiz sekarang **"-"**. Kalau matching didukung, mohon `GET /quiz/summary` bisa dipisah per jenis kuis (pilihan ganda vs matching).

### 2.9 OCR masih mode tiruan (mock) 🔴
- `/recognize` mengembalikan kata acak dari kamus selama `ML_SERVICE_URL` kosong. Alur FE sudah siap untuk hasil asli.
- Butuh dari tim ML/backend: URL service ML + `ML_API_KEY` di server yang dipakai bersama.

### 2.10 Alamat server untuk app 🟡
- FE sekarang memakai `http://10.0.2.2:8000/api/v1/` (localhost laptop, khusus emulator), diatur di `frontend/app/build.gradle.kts` → `API_BASE_URL`.
- **Mohon info:** alamat backend yang dipakai bersama (IP/VPS) untuk testing di HP fisik.
- Untuk rilis sebaiknya **HTTPS**. FE sementara mengizinkan `http` (`usesCleartextTraffic`) untuk pengembangan.

---

## 3. Catatan kecil (tidak mendesak)

- Grafik "Aktivitas mingguan" di Home dulu berlabel "kata / hari", padahal `week.days[].scans` adalah **jumlah scan**. Label FE sudah diganti jadi "scan / hari". Kalau ingin per kata, perlu `unique_words` per hari.
- `GET /health` tidak memakai bungkus `ApiResponse` seperti endpoint lain. Belum dipakai FE; cukup diketahui.
- Kuis FE hanya meminta `question_type=arabic_to_indonesian` karena layar menampilkan teks Arab dengan pilihan arti Indonesia.

---

**Legenda:** 🔴 fitur belum bisa jalan · 🟠 jalan dengan solusi sementara, perlu keputusan · 🟡 perbaikan kecil / informasi
