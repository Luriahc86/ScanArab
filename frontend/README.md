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

