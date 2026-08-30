# 📱 MufradatAR — AR Pengenalan Kosa Kata Bahasa Arab

![Platform](https://img.shields.io/badge/Platform-Android-3DDC84?logo=android)
![OCR](https://img.shields.io/badge/OCR-QARI--OCR--v0.3-blue)
![Backend](https://img.shields.io/badge/Backend-FastAPI-green)
![Status](https://img.shields.io/badge/Status-Capstone--Development-yellow)

> **MufradatAR** adalah aplikasi capstone berbasis Android yang menggabungkan teknologi **Augmented Reality (AR)** dan **Optical Character Recognition (OCR)** untuk membantu pengguna mengenali dan menerjemahkan kosa kata bahasa Arab cetak ke dalam Bahasa Indonesia secara real-time.

---

## 🎯 Latar Belakang
Proyek ini dikembangkan sebagai tugas akhir (Capstone) oleh mahasiswa Program Studi Informatika, **Institut Teknologi Kalimantan (ITK)**, di bawah bimbingan Bapak Riska K Abdullah. 

Aplikasi ini memanfaatkan model AI **QARI-OCR** (Qwen2-VL-2B) yang dijalankan di sisi server untuk membaca teks Arab dari kamera HP, lalu menerjemahkannya menggunakan **NLLB-200** (Meta). Hasil terjemahan kemudian ditampilkan sebagai **label 3D** yang menempel di atas objek teks menggunakan ARCore.

---

## ✨ Fitur Utama

| No | Fitur | Deskripsi |
| :--- | :--- | :--- |
| 1 | **Scan & OCR** | Deteksi teks Arab cetak (dengan harakat) melalui kamera HP menggunakan CameraX. |
| 2 | **Terjemahan Real-time** | Teks Arab langsung diterjemahkan ke Bahasa Indonesia. |
| 3 | **AR Overlay 3D** | Label terjemahan muncul sebagai objek 3D di atas area teks (ARCore). |
| 4 | **Kuis Interaktif** | Latihan pemahaman kosa kata dengan mode pilihan ganda dan mencocokkan. |
| 5 | **Riwayat Scan (History)** | Menyimpan daftar kata yang pernah di-scan beserta artinya. |
| 6 | **Audio Pelafalan** | Playback suara pelafalan kata Arab (Android TTS). |

---

## 🏗️ Arsitektur Sistem
