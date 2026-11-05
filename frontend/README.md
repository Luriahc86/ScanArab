# 📱 MufradatAR Frontend (Android Native Kotlin)

Aplikasi Android Augmented Reality untuk pengenalan kosakata bahasa Arab dengan **CameraX**, **ARCore**, dan **Jetpack Compose**.

---

## ⚠️ PENTING: Cara Membuka di Android Studio

Karena repositori ini menggunakan struktur monorepo (`frontend/` dan `backend/`), saat membuka proyek di **Android Studio**:

1. Buka Android Studio.
2. Pilih menu **File** $\rightarrow$ **Open...**
3. **PILIH FOLDER `frontend`** (bukan root folder MufradatAR).
4. Klik **OK** dan tunggu Gradle Sync selesai.

---

## 🛠️ Stack & Prasyarat

- **Min SDK:** 26 (Android 8.0 Oreo)
- **Target SDK:** 34+
- **Bahasa:** Kotlin (Jetpack Compose, Material 3)
- **Kamera:** CameraX
- **AR:** Google Play Services for AR (ARCore) + SceneView
- **Network:** Retrofit2 + OkHttp3
- **Local DB:** Room Persistence Library

---

## 🔌 Menyambungkan ke Backend

Semua panggilan API lewat `data/ScanArabRepository.kt`. Alamat server diatur saat build:

| Menjalankan di | Alamat |
|---|---|
| Emulator (bawaan) | `http://10.0.2.2:8000/api/v1/` (otomatis, tidak perlu diubah) |
| HP fisik (satu Wi-Fi dengan laptop) | tambahkan `SCANARAB_API_URL=http://<ip-laptop>:8000/api/v1/` ke `gradle.properties` |

Backend dijalankan dengan `uvicorn app.main:app --host 0.0.0.0 --port 8000` (lihat `backend/README.md`).
Build debug mengizinkan HTTP biasa; build release hanya HTTPS.

### Menjalankan test

```bash
# Unit test (tidak butuh server)
./gradlew testDebugUnitTest

# Ditambah pemeriksaan GET baca-saja pada backend sungguhan yang sudah tersedia
./gradlew testDebugUnitTest -PSCANARAB_TEST_API_URL=http://localhost:8000/api/v1/
```

Tes perjalanan pengguna yang menambah/mengubah/menghapus data tidak berjalan hanya dengan URL tersebut.
Tes itu memerlukan `-PSCANARAB_ALLOW_MUTATION_TESTS=true` dan hanya boleh dijalankan pada environment/data uji yang diizinkan. Tidak perlu mengubah aturan autentikasi atau rate limit server untuk pemeriksaan baca-saja.

Lihat [FRONTEND_INTEGRATION.md](FRONTEND_INTEGRATION.md) untuk pemetaan API, konfigurasi frontend,
keterbatasan bank soal/matching/email, serta hasil validasi. Laporan membedakan pengujian kontrak dari request ke backend nyata.

## Checklist kebutuhan backend — 5 November 2026

Pemeriksaan membandingkan versi saat laporan frontend dibuat (`78e67d4`) dengan checkout lokal
`90cc7ac`, yang mencakup update backend `65059ae`. Update tersebut hanya mengubah dua file
scan; tidak menambahkan endpoint baru. Status berikut berdasarkan pembacaan kode dan OpenAPI,
bukan bukti keberhasilan pada server. Versi deployment atau perubahan yang belum masuk checkout
ini belum diperiksa.

- [x] Kesalahan indentasi pada endpoint scan yang dilaporkan sebelumnya sudah diperbaiki.
- [x] Import `Literal` pada model respons scan sudah ditambahkan.
- [ ] Scan berhasil dari aplikasi sampai respons server: masih ada referensi `img_meta` yang belum didefinisikan; koneksi runtime belum terverifikasi.
- [ ] CRUD bank soal admin untuk Pilihan Ganda dan Matching Gambar: belum tersedia.
- [ ] Total bank gabungan serta aturan 40–70 soal: metadata dan pembatasan belum tersedia.
- [ ] Unggah/edit gambar soal, URL gambar, dan retry upload berdasarkan ID soal: belum tersedia.
- [ ] Kuis matching bergambar dan submit ID pasangan: belum tersedia.
- [ ] Hapus akun permanen, jika dibutuhkan: `DELETE /admin/users/{id}` masih hanya menonaktifkan akun.
- [ ] Pengiriman email reset atau error saat layanan email tidak tersedia: belum diimplementasikan; token masih dicatat ke log.
- [ ] Upload foto profil: belum tersedia; UI tetap menggunakan inisial.
- [ ] Kunci idempotensi untuk scan/submit kuis: belum tersedia.

Login dengan `user.role`, daftar akun admin, dan penonaktifan user sudah tersedia **sebelum update
terbaru** serta sudah dipetakan di frontend. Judul commit menyebut akun admin, tetapi Git tidak
membuktikan keberadaan atau role akun di database. Akun admin/user belum diverifikasi melalui login.
API tambah/edit akun yang ada tidak menambah kebutuhan UI: panel admin tetap hanya melihat dan
menonaktifkan user sesuai lingkup frontend.

**Verifikasi terbaru:** 66 file Python dalam `backend/app` lolos pemeriksaan sintaks baca-saja.
GET health pada port lokal 8000 dan 8001 sama-sama gagal terhubung. Build Android, tes backend,
login, dan pengujian emulator tidak dijalankan ulang pada tinjauan dokumentasi ini.

Rincian bukti, perbedaan dokumentasi backend dengan implementasi, dan pekerjaan frontend berikutnya
ada di [pembaruan backend dalam laporan integrasi](FRONTEND_INTEGRATION.md#pembaruan-backend-5-november-2026).

