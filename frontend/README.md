# ScanArab Android

Kotlin, Jetpack Compose, CameraX, Retrofit, dan OkHttp. Min SDK 24; target dan
compile SDK 37. Gunakan Android Studio yang mendukung AGP dan SDK proyek, serta JDK lengkap.

## Run

1. Buka folder `frontend` di Android Studio dan tunggu Gradle Sync.
2. Jalankan backend, pilih emulator, lalu Run.
3. Login: akun admin membuka panel admin, akun user membuka Beranda.

Sesi tersimpan diperiksa kembali melalui `/auth/me` ketika aplikasi dibuka.
Jika token tidak berlaku, aplikasi mengarahkan pengguna kembali ke login.

## Alamat API

Emulator memakai `http://10.0.2.2:8000/api/v1/` secara bawaan.
Untuk HP pada Wi-Fi yang sama, tambahkan ke `frontend/gradle.properties`:

```properties
SCANARAB_API_URL=http://<ip-laptop>:8000/api/v1/
```

Build release membutuhkan HTTPS dan signing. Atur URL menggunakan properti Gradle
yang sama, atau `-PSCANARAB_API_URL=https://<server>/api/v1/` saat build.

## Struktur kode

- `data/`: model API, Retrofit, repository, serta penyimpanan sesi dan gambar lokal.
- `navigation/`: perpindahan layar dan penghubung UI dengan repository.
- `ui/`: layar fitur, komponen bersama, dan tema.

Panduan [backend](../backend/README.md) dan [admin](../backend/ADMIN.md).
