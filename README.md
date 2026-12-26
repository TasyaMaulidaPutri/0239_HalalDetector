# Halal Detector (Mobile)

Aplikasi Android untuk memeriksa status kehalalan produk dari foto label komposisi.
Teks komposisi dibaca dengan **ML Kit Text Recognition** (on-device), lalu dianalisis
oleh backend menggunakan **Gemini**. Pengguna juga bisa mengatur daftar bahan yang ingin dihindari.

> Proyek Akhir Pemrograman Aplikasi Mobile (PAM) 2026
> Nama: Tasya Maulida Putri · NIM: 20240140239
> Repo backend: `0239_API_HalalDetector`

## Status Fitur

| Fitur | Status |
|---|---|
| Splash & Onboarding | ✅ Selesai |
| Register & Login (JWT + refresh token) | ✅ Selesai |
| Profil & Logout | ✅ Selesai |
| Bahan Dihindari (tambah, lihat, ubah, hapus, cari, aktif/nonaktif) | ✅ Selesai |
| Scan Komposisi (kamera/galeri + ML Kit OCR) | 🚧 Dikerjakan |
| Analisis Kehalalan (Gemini via backend) | ⏳ Belum |
| Riwayat Scan | ⏳ Belum |
| Favorit | ⏳ Belum |

## Teknologi

- Kotlin + Jetpack Compose (Material 3)
- Navigation Compose
- Arsitektur MVVM (ViewModel + StateFlow) dengan Repository
- Retrofit + OkHttp (Bearer token & refresh token otomatis)
- DataStore Preferences (penyimpanan token sesi)
- ML Kit Text Recognition (OCR di perangkat)
- Backend: Node.js + Express + MySQL + Gemini

## Struktur Folder (per fitur)

```
com.example.myhalaldetector
├── data
│   ├── local        # DataStore sesi, penyimpanan foto
│   ├── ocr          # ML Kit Text Recognition
│   ├── remote       # Retrofit ApiService, interceptor, DTO
│   └── repository   # Repository per fitur
├── di               # AppContainer (dependency injection manual)
├── ui               # Layar + ViewModel per fitur
│   ├── auth, avoided, home, main, navigation,
│   ├── onboarding, profile, splash, components, theme
└── util             # Resource, safeApiCall, Validator
```

## Cara Menjalankan

1. Jalankan backend (`0239_API_HalalDetector`) dan MySQL. Lihat README repo backend.
2. Buka project ini di Android Studio, lalu tunggu Gradle sync selesai.
3. Sambungkan emulator atau HP (USB debugging aktif), lalu teruskan port backend:
   ```
   adb reverse tcp:3000 tcp:3000
   ```
4. Klik **Run**.

Alamat backend diatur di `app/build.gradle.kts` (`API_BASE_URL`), default `http://localhost:3000/`.

## Minimum Requirement

- Android 8.0 (API 26) ke atas