# Halal Detector (Mobile)

Aplikasi Android untuk memeriksa status kehalalan produk dari foto label komposisi.
Foto diambil dengan **CameraX** atau dipilih dari galeri, teks komposisi dibaca dengan
**ML Kit Text Recognition** (on-device), lalu dianalisis oleh backend menggunakan **Gemini**.
Pengguna juga dapat menyimpan riwayat scan, menandai produk favorit, dan mengatur daftar
bahan yang ingin dihindari.

> Proyek Akhir Pemrograman Aplikasi Mobile (PAM) 2026
> Nama: Tasya Maulida Putri · NIM: 20240140239
> Repo backend: `0239_API_HalalDetector`

## Status Fitur

| Fitur | Status |
|---|---|
| Splash & Onboarding (3 layar) | ✅ Selesai |
| Register & Login (JWT + refresh token) | ✅ Selesai |
| Profil & Logout | ✅ Selesai |
| Bahan Dihindari (tambah, lihat, ubah, hapus, cari, aktif/nonaktif) | ✅ Selesai |
| Scan Komposisi (izin kamera, CameraX, galeri, ML Kit OCR, edit teks) | ✅ Selesai |
| Analisis Kehalalan (Gemini via backend, penanda bahan dihindari, disclaimer) | ✅ Selesai |
| Riwayat Scan (tambah, lihat, ubah, hapus satu/banyak, cari, filter status) | ✅ Selesai |
| Favorit (tandai, lihat, ubah catatan, hapus dari favorit, cari) | ✅ Selesai |

## Fitur Utama

| Kode | Fitur | Keterangan |
|---|---|---|
| F1 | Autentikasi | Register, login, logout, refresh token otomatis, token disimpan di DataStore |
| F2 | Scan & Analisis | Foto dari CameraX/galeri, OCR on-device, teks bisa diedit, analisis status tiap bahan oleh Gemini, penanda bahan dihindari, "Hindari bahan ini", disclaimer |
| F3 | Riwayat Scan (CRUDS) | Simpan hasil scan beserta nama produk, merek, kategori; lihat daftar & detail; ubah; hapus satu/banyak; cari & filter status |
| F4 | Favorit | Tandai riwayat sebagai favorit dengan catatan, ubah catatan, hapus dari favorit tanpa menghapus riwayat, cari |
| F5 | Bahan Dihindari (CRUDS) | Daftar bahan alergi/pribadi yang otomatis ditandai pada scan berikutnya |

Status ditampilkan dengan warna, ikon, dan teks:
🟢 Halal · 🔴 Haram · 🟡 Syubhat · ⚪ Tidak Dikenal

## Teknologi

- Kotlin + Jetpack Compose (Material 3)
- Navigation Compose
- Arsitektur MVVM (ViewModel + StateFlow) dengan Repository
- Retrofit + OkHttp (Bearer token & refresh token otomatis)
- DataStore Preferences (penyimpanan token sesi)
- CameraX (kamera belakang di dalam aplikasi)
- ML Kit Text Recognition (OCR di perangkat)
- Penyimpanan foto lokal di storage internal aplikasi
- Backend: Node.js + Express + MySQL + Gemini API

## Struktur Folder (per fitur)

```
com.example.myhalaldetector
├── data
│   ├── local        # DataStore sesi, penyimpanan foto
│   ├── ocr          # ML Kit Text Recognition
│   ├── remote       # Retrofit ApiService, interceptor, authenticator, DTO
│   └── repository   # Repository per fitur (Auth, Scan, History, Avoided)
├── di               # AppContainer (dependency injection manual)
├── ui               # Layar + ViewModel per fitur
│   ├── auth         # Login & Register
│   ├── avoided      # Bahan Dihindari
│   ├── favorite     # Favorit
│   ├── history      # Riwayat & Detail Riwayat
│   ├── home         # Beranda
│   ├── main         # Bottom navigation
│   ├── navigation   # Rute & NavHost
│   ├── onboarding   # Onboarding
│   ├── profile      # Profil & Logout
│   ├── scan         # Scan, kamera, OCR, hasil analisis
│   ├── splash       # Splash
│   ├── components   # Komponen UI reusable
│   └── theme        # Warna, tipografi, tema
└── util             # Resource, safeApiCall, Validator, DateFormatter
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
HTTP hanya dipakai untuk pengembangan lokal.

## Minimum Requirement

- Android 8.0 (API 26) ke atas
- Kamera belakang (opsional, bisa memakai galeri)
- Koneksi internet

## Dokumentasi API

Endpoint backend didokumentasikan dalam koleksi Postman di repository `0239_API_HalalDetector`.
Endpoint yang dipakai aplikasi: `/auth/register`, `/auth/login`, `/auth/refresh`, `/auth/logout`,
`/auth/me`, `/analyze`, `/scans`, `/scans/bulk-delete`, `/avoided-ingredients`.

## Skenario Pengujian Manual

Alur utama diuji manual pada HP Samsung Galaxy A56 (Android 16) dan emulator.

| No | Fitur | Skenario | Hasil yang diharapkan | Hasil |
|---|---|---|---|---|
| 1 | Autentikasi | Register dengan email yang sudah terdaftar | Muncul pesan error email sudah terdaftar | ✅ |
| 2 | Autentikasi | Login dengan password salah | Muncul pesan error tanpa masuk aplikasi | ✅ |
| 3 | Autentikasi | Login benar, tutup aplikasi, buka lagi | Langsung masuk Beranda (sesi tersimpan) | ✅ |
| 4 | Autentikasi | Logout dari Profil | Kembali ke halaman Login | ✅ |
| 5 | Scan | Buka Scan pertama kali | Muncul permintaan izin kamera | ✅ |
| 6 | Scan | Tolak izin kamera | Muncul pesan izin diperlukan, aplikasi tidak crash | ✅ |
| 7 | Scan | Potret label komposisi dengan CameraX | Teks komposisi tampil dan bisa diedit | ✅ |
| 8 | Scan | Pilih foto dari galeri | Teks komposisi tampil dan bisa diedit | ✅ |
| 9 | Scan | Analisis teks `gula, gelatin, E471, lemak babi` | Status tiap bahan tampil berwarna, status produk Haram, disclaimer muncul | ✅ |
| 10 | Scan | Analisis saat backend mati | Muncul pesan tidak dapat terhubung, aplikasi tidak crash | ✅ |
| 11 | Scan | Tekan "Hindari bahan ini" pada hasil | Bahan masuk ke daftar Bahan Dihindari | ✅ |
| 12 | Scan | Simpan hasil dengan nama, merek, kategori | Muncul konfirmasi tersimpan di Riwayat | ✅ |
| 13 | Riwayat | Buka tab Riwayat | Daftar terurut dari yang terbaru | ✅ |
| 14 | Riwayat | Cari nama produk dan filter status | Daftar tersaring sesuai kata kunci dan status | ✅ |
| 15 | Riwayat | Ubah nama produk dan kategori di Detail | Data riwayat berubah | ✅ |
| 16 | Riwayat | Tekan lama, pilih beberapa, lalu hapus | Riwayat terpilih terhapus | ✅ |
| 17 | Favorit | Tandai riwayat sebagai favorit dengan catatan | Riwayat muncul di tab Favorit beserta catatannya | ✅ |
| 18 | Favorit | Ubah catatan dan cari di Favorit | Catatan berubah, pencarian berfungsi | ✅ |
| 19 | Favorit | Hapus dari Favorit | Hilang dari Favorit, tetap ada di Riwayat | ✅ |
| 20 | Bahan Dihindari | Tambah bahan dengan nama yang sudah ada | Muncul pesan bahan sudah ada | ✅ |
| 21 | Bahan Dihindari | Tambah "susu", lalu scan produk berisi whey | Whey ditandai sebagai bahan dihindari beserta alasannya | ✅ |
| 22 | Bahan Dihindari | Nonaktifkan, ubah, dan hapus bahan | Data berubah sesuai aksi | ✅ |
| 23 | Validasi | Isi form dengan emoji atau simbol `< >` | Muncul pesan error pada field | ✅ |

## Progress Mingguan

Linimasa pengembangan aplikasi mobile Halal Detector berdasarkan riwayat git commit.
Backend (REST API) dikembangkan di repository terpisah: `0239_API_HalalDetector`.

### 📅 Minggu 1 (21 Desember 2026 - 27 Desember 2026)

- **Inisialisasi Project** (`e64d83d`): Pembuatan project Android dengan Jetpack Compose, pengaturan dependency (Navigation Compose, Retrofit, OkHttp, DataStore), dan tema warna aplikasi.
- **Fondasi Data & Utilitas** (`963be38`, `13bda43`, `ab063a8`, `c56d8b7`): Utilitas `Resource`, `safeApiCall`, dan `Validator`; data layer autentikasi dengan DataStore, Retrofit, `AuthInterceptor`, dan `TokenAuthenticator` (refresh token otomatis); `AppContainer` untuk dependency injection manual; penyesuaian nama tema.
- **Autentikasi & Tampilan Dasar (F1)** (`0dd285f`, `45c328e`, `fbe9938`, `352854c`, `1ebd64c`, `d269c0d`): Komponen form reusable (`AppTextField`, `PasswordTextField`, `LoadingButton`), halaman Splash dan Onboarding, Login dan Register dengan validasi, Beranda dan Profil dengan logout, navigasi aplikasi dengan bottom navigation 5 menu, serta konfigurasi base URL untuk koneksi lewat `adb reverse`.
- **Bahan Dihindari (F5 - CRUDS)** (`5b34863`, `5d1c1d6`, `ba95140`, `5fc2700`, `8384a49`, `4d63813`): DTO dan endpoint `/avoided-ingredients`, repository, validasi nama bahan dan catatan, ViewModel (daftar, cari, tambah, ubah, aktif/nonaktif, hapus), halaman dengan dialog form dan konfirmasi hapus, serta integrasi ke bottom navigation.
- **Dokumentasi & Konfigurasi Repository** (`9e10223`, `e6dcd96`): README berisi status fitur, teknologi, dan cara menjalankan; folder `.idea` dikeluarkan dari git.
- **Fondasi OCR & Penyimpanan Foto** (`537ed2c`, `15383f1`, `fc92aa4`): Dependency ML Kit Text Recognition, penyimpanan foto scan di storage internal aplikasi, dan helper OCR on-device.
- **Data Layer & ViewModel Scan (F2)** (`5ea2030`, `a032dbb`, `bc0f358`, `649b29d`, `4db2fbd`, `69da94a`): DTO dan endpoint `/analyze` serta `/scans`, `ScanRepository`, validasi teks komposisi dan data produk, serta `ScanViewModel` untuk alur foto, OCR, analisis, dan simpan riwayat.

### 📅 Minggu 2 (28 Desember 2026 - 30 Desember 2026)

- **Tampilan Scan & Hasil Analisis (F2)** (`43ede59`, `8d15497`, `914b508`, `38dea8e`, `2d24751`, `67fa0e1`, `374afc0`, `bbc2ddb`): Komponen `StatusBadge` dengan warna status, pratinjau foto dari penyimpanan lokal, tampilan hasil analisis beserta disclaimer, halaman Scan (kamera, galeri, edit teks OCR), rute dan factory ViewModel, serta aktivasi tombol Mulai Scan di Beranda.
- **Penyempurnaan Scan Sesuai SRS** (`b1f8b86`, `fcd680c`, `69db414`, `7b55741`): Pemeriksaan dan permintaan izin kamera (REQ-SCAN-2), pengambilan bagian komposisi dari teks OCR, perbaikan aplikasi tertutup saat izin kamera belum diberikan, field kategori produk, dan tombol "Hindari bahan ini" di halaman hasil (REQ-SCAN-18).
- **Data Layer & ViewModel Riwayat dan Favorit (F3, F4)** (`8c6f2ee`, `b8baa49`, `0b330cc`, `eaac37f`, `5bacfbc`, `40a1179`, `6dca336`, `0fc6f84`): DTO ubah dan hapus banyak, endpoint daftar/detail/ubah/hapus riwayat, `HistoryRepository`, format waktu scan dari UTC ke waktu lokal, `ScanListViewModel` yang dipakai bersama oleh `HistoryViewModel` dan `FavoriteViewModel`, serta `ScanDetailViewModel`.
- **Tampilan Riwayat, Favorit, & Detail (F3, F4)** (`54c155c`, `c19bbfa`, `b147d7e`, `46b8f25`, `bcb39cd`, `b47b933`, `72db60c`): Dialog tambah favorit dengan catatan, komponen kartu dan daftar riwayat, halaman Riwayat (cari, filter status, pilih dan hapus banyak), halaman Favorit (cari, ubah catatan, hapus dari favorit), halaman Detail (foto, detail bahan, ubah, favorit, hapus), serta integrasi ke navigasi.
- **Kesesuaian dengan SRS 4.1 & 4.2** (`45023cf`, `58bedd4`, `536f573`, `8d1b64e`): Update status fitur dan progress di README, kamera belakang di dalam aplikasi menggunakan CameraX, serta ikon pada badge status dan penanda bahan dihindari agar status tidak hanya dibedakan lewat warna.

### Ringkasan

| Minggu | Periode | Fokus | Jumlah Commit |
|---|---|---|---|
| 1 | 21 - 27 Des 2026 | Setup, autentikasi, bahan dihindari, fondasi scan | 28 |
| 2 | 28 - 30 Des 2026 | Tampilan scan, riwayat, favorit, penyempurnaan sesuai SRS | 31 |