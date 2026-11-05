# Status integrasi frontend ScanArab

Diperbarui 6 November 2026. Acuan backend: checkout `d34f820` (bank soal `b82f8e7`,
perbaikan scan `bf97240`). Perubahan pekerjaan ini hanya frontend. Catatan lama yang sudah
terpenuhi diringkas; tidak ada perubahan backend, database, role, seed, atau akun hardcode.

## Pekerjaan tim backend yang masih terbuka

| Kebutuhan | Yang masih diperlukan |
|---|---|
| Email reset | Pengiriman email nyata atau error layanan yang jelas. Saat ini token hanya dicatat ke log/dikembalikan pada mode uji. Frontend sudah memiliki form kode/password dan tidak menjamin email terkirim. |
| Batas maksimum 70 saat request bersamaan | Pemeriksaan jumlah lalu insert belum atomik. Frontend memakai total server, menonaktifkan tambah saat penuh, dan menangani `QUESTION_BANK_FULL`; ini tidak menggantikan jaminan server. |
| Validasi edit arti | `PATCH admin/questions/{id}` perlu menolak `meaning` yang kosong setelah trim. Frontend sudah menolak input hanya spasi. |
| Dokumentasi scan 207 | Handler sudah mengirim HTTP 207/`partial_success`, tetapi daftar respons OpenAPI belum mencantumkan 207. Frontend sudah menangani kontrak handler tersebut. |
| Riwayat OCR parsial | Scan tanpa terjemahan disimpan dengan `vocab=null`, sehingga teks OCR tidak tersedia saat membuka ulang riwayat. Jika teks harus dipertahankan, respons riwayat perlu field teks OCR tersimpan; frontend menampilkan informasi detail belum tersedia. |
| Idempotensi | Kunci request untuk scan/submit kuis belum tersedia. Tombol berulang dan retry otomatis dicegah frontend; retry manual setelah timeout tetap dapat menyimpan ulang jika request pertama sudah diproses server. |
| Hapus akun permanen, jika diwajibkan | DELETE akun masih menonaktifkan akses dan mencabut sesi. UI menjelaskan penonaktifan; penghapusan permanen membutuhkan kontrak server berbeda. |
| Foto profil, jika diaktifkan | Belum ada upload/avatar URL. Frontend memakai inisial tanpa tombol upload. |

**Sudah tersedia di backend:** CRUD bank soal kedua jenis, total gabungan/minimum/maksimum,
upload/ganti gambar, kuis matching berbasis ID, dan hasil scan parsial. Kebutuhan ini tidak
lagi menunggu endpoint baru. Login/role dan manajemen akun juga sudah tersedia.

## Frontend yang sudah dikerjakan

- [x] Login normal, pemeriksaan sesi dan role API, logout, serta penanganan sesi kedaluwarsa.
- [x] Panel admin dan daftar akun; konfirmasi penonaktifan, proteksi akun admin, dan error tanpa menghilangkan baris seolah berhasil.
- [x] Dua tab bank soal: list dengan pagination, detail, tambah, edit, serta hapus dengan konfirmasi dan penanganan kegagalan.
- [x] Total memakai `data.summary.total_questions` seluruh bank; penanda di bawah 40, tambah dinonaktifkan saat 70 atau jumlah belum dapat dimuat.
- [x] Pilihan ganda meminta Arab, arti benar, transliterasi opsional. Opsi kuis tetap dari backend.
- [x] Form matching hanya Arab dan gambar perangkat (JPG/PNG/WEBP, maksimal 5 MB); validasi sebelum create/upload, URL gambar respons, loading/error/retry gambar.
- [x] ID hasil create disimpan sebelum upload dan ikut state tersimpan Android. Retry upload memakai ID yang sama; edit tanpa penggantian mempertahankan gambar lama. Soal tanpa gambar dapat dilengkapi lagi melalui daftar/detail.
- [x] Matching memuat pasangan/gambar API, menjaga satu gambar per pasangan, menangani kurang dari 4 soal, dan mengirim ID pasangan/gambar. Hasil memakai skor server; kegagalan memiliki retry; sesi berikutnya memuat ulang.
- [x] Respons scan 207 menampilkan OCR dan pesan terjemahan belum tersedia. Label OCR mock tetap tampil. Hasil parsial hanya diterima pada endpoint scan.
- [x] Ringkasan kuis menampilkan gabungan 10 jawaban terakhir sesuai API, bukan mengklaim statistik terpisah per jenis.
- [x] Beranda, profil, statistik, riwayat, password/reset, tema dan inset tetap mengikuti implementasi sebelumnya. Komponen baru memakai tema aplikasi.

## Kontrak yang dipakai

Semua path berikut relatif terhadap `/api/v1/`, memakai envelope `data` dan token sesi untuk
endpoint terautentikasi. `GET/POST/PATCH/DELETE admin/questions` hanya untuk admin.

| Fitur | Endpoint dan field penting |
|---|---|
| Bank dan jumlah | `GET admin/questions?type=multiple_choice\|matching_image&page&limit`: `items`, `pagination`, `summary` (`total_questions`, `minimum_questions`, `maximum_questions`). Total tidak mengikuti filter tab. |
| Create/detail/edit/delete | `POST admin/questions`, `GET/PATCH/DELETE admin/questions/{question_id}`. `type`, `arabic` maks 150, `meaning` maks 255 untuk pilihan ganda, `transliteration` opsional maks 150; respons `id`, `image_url` nullable. PATCH tidak mengubah tipe. |
| Gambar | `PUT admin/questions/{question_id}/image`, multipart `image`. Default backend 5 MB; server mengembalikan URL absolut `/uploads/...`. Frontend juga menangani URL relatif terhadap root server tanpa mengirim token ke URL gambar. |
| Pilihan ganda | `GET quiz/vocab`; `POST quiz/submit` dengan `answers[{word_id,question_type,selected_answer}]`. `word_id` adalah ID bank soal, `question_id` nomor urut sesi. |
| Matching | `GET quiz/matching?limit=4`: `pairs[{question_id,arabic}]`, `images[{image_id,image_url}]`; `POST quiz/matching/submit`: `answers[{question_id,selected_image_id}]` menghasilkan `total/correct/score`. |
| Scan | `POST recognize`, multipart `image`; HTTP 200 atau 207, `harakat_status`, `translation_status`, `translation_error_code`, `meta.ocr_mode`. |
| Akun/profil/password | `auth/login`, `auth/me`, `auth/profile`, `auth/logout`, `auth/change-password`, `auth/forgot-password`, `auth/reset-password` (`token`, `new_password`); `admin/users` untuk list/penonaktifan. |
| Riwayat/statistik | `GET history`, `GET/DELETE history/{id}`, `GET stats/me`, `GET quiz/summary`. |

40-70 adalah jumlah bank gabungan; 4 adalah minimum soal/pasangan untuk kuis, bukan target bank.
Kamus lama tidak mengisi bank soal otomatis. Batas gambar frontend mengikuti default backend
5 MB; penolakan ukuran dari server tetap ditampilkan bila environment memakai batas berbeda.

## Bukti pengujian dan batas verifikasi

- GET nyata health pada `127.0.0.1:8000` dan `127.0.0.1:8001` gagal terhubung. **Belum ada bukti keberhasilan fitur terhadap backend ScanArab nyata.**
- Pemetaan diperiksa terhadap handler/schema dan OpenAPI. Pengujian menggunakan MockWebServer/fixture khusus tes, tanpa memutasi database backend.
- **Build akhir lulus:** `:app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest`. Unit test **42 lulus, 2 tes live dilewati**; lint **0 error, 49 warning**. Bukti: `validation/build-final-nov6.log`, `unit-test-summary-nov6.json`, `lint-summary-nov6.json`.
- **Emulator Pixel 7/API 37, halaman 16 KB: 11 tes lulus.** Mencakup sesi/role, batas bank global, form matching, kegagalan hapus, retry upload memakai ID yang sama setelah restorasi state komponen, pemuatan gambar, retry submit dan sesi kuis baru, serta tema terang/gelap. Bukti: `validation/instrumentation-final-nov6.log`. Kegagalan awal berasal dari lookup host pada fixture tes dan sudah diperbaiki sebelum pengulangan yang lulus.
- Screenshot komponen telah ditinjau: `validation/bank-light-nov6.png`, `bank-dark-nov6.png`, `matching-dark-nov6.png`, dan `scan-partial-{light,dark}-nov6.png`. Gambar/data dalam screenshot merupakan fixture tes, bukan akun atau bank soal produksi.
- Belum diuji dengan akun/backend nyata: login admin/user, scan kamera/galeri sampai OCR, CRUD/gambar, kuis/submission, password/email, serta statistik/riwayat. Keberadaan akun tidak dapat dibuktikan oleh judul commit.
- Belum diuji penuh pada perangkat: pemilihan file lewat aplikasi galeri/provider, pemulihan seluruh navigasi setelah proses aplikasi dimatikan, serta semua variasi system bar/navigasi tiga tombol. Restorasi ID diuji pada komponen editor; soal yang sudah dibuat juga dapat dilanjutkan dari daftar/detail API.

APK debug: `app/build/outputs/apk/debug/app-debug.apk`. URL bawaan untuk emulator;
lihat [README](README.md) untuk konfigurasi perangkat fisik dan perintah pemeriksaan.
