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

# Ditambah test integrasi ke backend sungguhan (backend harus jalan, RATE_LIMIT_ENABLED=false)
./gradlew testDebugUnitTest -PSCANARAB_TEST_API_URL=http://localhost:8000/api/v1/
```

