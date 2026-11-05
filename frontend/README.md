# ScanArab Android

Frontend mobile memakai Kotlin, Jetpack Compose/Material 3, CameraX, Retrofit, dan OkHttp.
Buka folder **frontend** langsung di Android Studio. Min SDK 24; compile/target SDK 37.

## Status pekerjaan

Integrasi bank soal admin, jumlah gabungan 40-70, gambar, kuis matching, dan hasil scan parsial
sudah diimplementasikan di frontend mengikuti backend `d34f820`.
Keberhasilan terhadap deployment backend nyata tetap harus diverifikasi.

Daftar pekerjaan backend yang masih terbuka dan bukti pengujian hanya dicatat di
[FRONTEND_INTEGRATION.md](FRONTEND_INTEGRATION.md), agar tidak ada checklist ganda yang berbeda.

## Alamat API

| Environment | Base URL |
|---|---|
| Emulator bawaan | `http://10.0.2.2:8000/api/v1/` |
| HP fisik | URL backend yang dapat diakses HP, termasuk `/api/v1/` |

Atur `SCANARAB_API_URL` melalui `-P`, environment, atau `local.properties` (urut prioritas).
Contoh: `./gradlew assembleDebug -PSCANARAB_API_URL=http://<ip-laptop>:8000/api/v1/`.
Jika backend memakai port 8001, sesuaikan port pada URL frontend. Debug mengizinkan HTTP;
release memerlukan HTTPS. URL gambar `/uploads/...` berasal dari root server, bukan prefix API.
`SCANARAB_STATS_UTC_OFFSET` mengikuti zona statistik backend; default 7 (WIB).
Jangan menyimpan password atau token dalam source/config build.

## Build dan pengujian

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug :app:assembleDebugAndroidTest
# Setelah emulator/perangkat tersedia:
./gradlew :app:connectedDebugAndroidTest
# Opsional: pemeriksaan GET baca-saja ke server yang sudah berjalan:
./gradlew :app:testDebugUnitTest -PSCANARAB_TEST_API_URL=http://localhost:8000/api/v1/
```

Tes dengan MockWebServer memeriksa kontrak/perilaku frontend, bukan keberhasilan backend asli.
Tes lama yang memutasi data hanya berjalan dengan `-PSCANARAB_ALLOW_MUTATION_TESTS=true`;
jangan aktifkan tanpa environment/data uji yang diizinkan. Tidak perlu seed, migrasi,
atau mengubah autentikasi backend untuk memeriksa frontend.
