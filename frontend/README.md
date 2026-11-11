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
| Emulator (bawaan) | `http://10.0.2.2:8001/api/v1/` (otomatis, sesuai `start_all.ps1`) |
| Emulator atau HP via `run_android.cmd` | `http://127.0.0.1:8001/api/v1/` melalui `adb reverse` |
| HP fisik via Wi-Fi | set `SCANARAB_API_URL=http://<ip-laptop>:8001/api/v1/` dan jalankan backend dengan host `0.0.0.0` |

Backend pada `start_all.ps1` mendengarkan di `0.0.0.0:8001` untuk akses HP melalui jaringan lokal. APK untuk akses LAN harus dibangun dengan `-PSCANARAB_API_URL=http://<ip-laptop>:8001/api/v1/`; HP dan laptop harus berada di jaringan yang saling dapat menjangkau. Izinkan port 8001 pada firewall Windows untuk jaringan lokal (lihat `backend/README.md`).

APK LAN dapat dibangun dengan `gradlew.bat :app:assembleDebug -PSCANARAB_API_URL=http://<ip-laptop>:8001/api/v1/`, lalu dipasang sebagai pembaruan ScanArab Dev. Setelah dipasang, aplikasi memakai koneksi LAN langsung tanpa ADB. Jika IP laptop berubah, bangun ulang APK dengan alamat baru. `run_android.cmd` tetap merupakan launcher untuk pengujian melalui ADB dan membangun APK dengan alamat loopback.
Build debug mengizinkan HTTP biasa; build release hanya HTTPS.
Build debug memakai ID `com.example.siarab.debug` dan tampil sebagai **ScanArab Dev**, sehingga dapat dipasang berdampingan dengan aplikasi `com.example.siarab` yang sudah ada di HP tanpa menghapus data aplikasi lama.

### Menjalankan test

```bash
# Unit test (tidak butuh server)
./gradlew testDebugUnitTest

# Ditambah pemeriksaan GET baca-saja pada backend sungguhan yang sudah tersedia
./gradlew testDebugUnitTest -PSCANARAB_TEST_API_URL=http://localhost:8001/api/v1/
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

## Pembaruan form admin (10 November 2026)

Bagian tinjauan 5 November di atas merupakan catatan historis. Form admin sekarang
terhubung ke API: daftar/cari/tambah/edit/hapus soal pilihan ganda dan matching,
unggah gambar matching, serta daftar/cari/tambah/edit/nonaktifkan/aktifkan akun user.
Akun admin tetap dilindungi. Jika upload gambar gagal setelah teks tersimpan,
tombol Simpan mengulang upload menggunakan ID soal yang sama.

Verifikasi: 35 tes unit lulus (termasuk 6 tes kontrak admin), 2 tes live opsional
dilewati; assembleDebug dan compileDebugAndroidTestKotlin berhasil. Tes UI perangkat
belum dijalankan karena tidak ada perangkat ADB terhubung.

APK LAN dibangun dengan `-PSCANARAB_API_URL=http://10.128.150.194:8001/api/v1/`.
Untuk memperbarui tanpa USB, unduh dari
`http://10.128.150.194:8001/uploads/scanarab-dev-admin.apk` lalu instal sebagai
pembaruan **ScanArab Dev**. Backend harus menyala dan HP harus dapat menjangkau
IP laptop tersebut. Jika IP laptop berubah, URL build perlu disesuaikan.

## Pembaruan Matching Gambar (10 November 2026)

Matching memakai `GET /quiz/matching` dan `POST /quiz/matching/submit` untuk
empat pasangan per ronde. Gambar dimuat dari `/uploads` di backend yang sama,
pasangan yang benar dikunci, sementara jawaban salah bisa dicoba lagi. Nilai
adalah jumlah pasangan benar dibagi seluruh percobaan, dikali 100; jumlah
percobaan dan nilai ditampilkan setelah server mengonfirmasi penyimpanan.
Keluar sebelum selesai membuang progres lokal.
Saat submit gagal, gunakan tombol coba simpan lagi. Kunci per ronde mencegah
hasil kuis ganda pada backend yang mendukung idempotensi.

APK pembaruan LAN: `http://10.128.150.194:8001/uploads/scanarab-dev-matching.apk`.

## Penanganan koneksi kuis (10 November 2026)

Permintaan GET yang gagal karena koneksi dicoba satu kali lagi; POST tidak
diulang otomatis. Pengiriman kuis pilihan ganda dan matching memakai header
`Idempotency-Key` yang tetap sama saat pengguna menekan coba simpan lagi.
Backend menyimpan hasil dan kunci dalam satu transaksi per sesi, sehingga
pengulangan yang sama tidak menambah percobaan lagi. Menutup aplikasi sebelum
penyimpanan berhasil tidak menjamin jawaban yang masih di memori bisa dipulihkan.

