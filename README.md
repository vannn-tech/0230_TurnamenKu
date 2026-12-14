# 0230_TurnamenKu

Aplikasi Android **TurnamenKu** untuk mengelola turnamen olahraga dan e-sport skala kampus: turnamen, tim, pemain,
pertandingan, dan klasemen. Dibuat untuk mata kuliah Pengembangan Aplikasi Mobile (tema Hiburan), mengikuti dokumen
SRS TurnamenKu.

## 1. Informasi Proyek

| | |
|---|---|
| Mahasiswa | Jovan Razan Praditya |
| NIM | 20240140230 |
| Kampus | Universitas Muhammadiyah Yogyakarta |
| Dosen | Haris Setyawan, S.T., M.Eng. |
| Repository API | `0230_API_TurnamenKu` |

## 2. Teknologi dan Struktur Kode

Kotlin, Jetpack Compose (Material 3), arsitektur MVVM (ViewModel dan StateFlow), Navigation Compose,
Retrofit dan OkHttp, kotlinx-serialization, DataStore Preferences. Aplikasi memakai satu `NavHost`
dan rute dalam `enum class AppRoute`.

```
data/local       SessionStore (DataStore)
data/remote      DTO, ApiService, NetworkModule (interceptor dan refresh token)
data/repository  AuthRepository, TurnamenRepository, TimRepository, PertandinganRepository
ui/navigation    AppRoute, AppNavHost
ui/components    komponen yang dipakai ulang (form, dropdown, pemilih jam, dialog hapus, pencarian, ikon)
ui/auth ui/home ui/turnamen ui/tim ui/pemain ui/pertandingan ui/profile   layar dan ViewModel
```

Fitur yang sudah ada:
- Register dan Login, sesi tersimpan di DataStore, refresh token otomatis, Profil dan Logout
- Beranda: daftar turnamen, pencarian, filter status, tarik untuk refresh
- Turnamen: tambah, ubah, hapus, dan detail (khusus panitia pemilik)
- Tim dan Pemain: daftar, cari, tambah, ubah, hapus
- Pertandingan: daftar, cari nama tim, filter status, tambah, input dan koreksi skor, hapus
- Tampilan berbeda per peran: tombol kelola hanya muncul untuk panitia

## 3. Cara Menjalankan

1. Jalankan API lebih dulu (lihat README `0230_API_TurnamenKu`).
2. Buka project di Android Studio, lalu Sync Gradle.
3. Atur alamat server di `data/remote/NetworkModule.kt` pada `NetworkConfig.BASE_URL`:
   - Emulator: `http://10.0.2.2:3000/`
   - Emulator dengan `adb reverse tcp:3000 tcp:3000`: `http://localhost:3000/`
   - HP fisik (satu Wi-Fi dengan laptop): `http://<IP laptop>:3000/`
4. Jalankan aplikasi. Akun contoh (password `password123`): `panitia@turnamenku.test` dan `peserta@turnamenku.test`.

Jika aplikasi tidak bisa terhubung, pastikan API berjalan dan port 3000 diizinkan di Windows Firewall.

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan aplikasi TurnamenKu yang direkonstruksi berdasarkan riwayat git commit:

### 📅 Minggu 1 - Pertemuan 9 (03 Desember 2026 - 10 Desember 2026)

- **Setup Project dan Dependensi** (`25c5178`): Dependensi Retrofit, Navigation Compose, DataStore, dan kotlinx-serialization.
- **Izin dan Konfigurasi Jaringan** (`1780d74`): Izin internet dan network security config untuk koneksi ke API lokal.
- **String Resource** (`1f99bb9`): Teks antarmuka aplikasi dikumpulkan di `strings.xml`.

### 📅 Minggu 2 - Pertemuan 10 (03 Desember 2026 - 10 Desember 2026)

- **Lapisan Data dan Jaringan** (`0d33996`, `61d8952`, `3eb279f`, `3209585`): DTO, `ApiService`, sesi di DataStore, klien jaringan dengan refresh token otomatis, dan repository.
- **Komponen UI dan Navigasi** (`391506c`, `feeeb02`): Komponen yang dipakai ulang, rute `AppRoute`, dan pabrik ViewModel.
- **Autentikasi dan Profil** (`65ab57d`, `cf7ca3f`, `b4be8d0`): Layar Login, Register, Profil, dan Logout.

### 📅 Minggu 3 - Pertemuan 11 (03 Desember 2026 - 10 Desember 2026)

- **Turnamen** (`6fc5b94`, `bfe3741`, `e00b9dd`): Beranda dengan pencarian dan filter, form tambah dan ubah, serta detail turnamen dengan daftar tim.

### 📅 Minggu 4 - Pertemuan 12 (03 Desember 2026 - 10 Desember 2026)

- **Tim dan Pemain** (`7a204dc`, `1c6ee3a`): Form dan detail tim, serta form pemain.
- **NavHost dan MainActivity** (`0db24c8`): Seluruh layar dihubungkan dalam satu `NavHost`.
- **Tangkapan Layar** (`99ea753`, `8fd165e`): Screenshot aplikasi di folder `docs/` dan tautannya di README.

### 📅 Minggu 5 - Pertemuan 13 (10 Desember 2026 - 17 Desember 2026)

- **Pertandingan dan Input Skor** (`cfca8e0`, `a487970`, `3777e33`): String resource, DTO, endpoint, dan repository pertandingan.
- **Komponen Dropdown dan Pemilih Jam** (`3a652b4`): `DropdownField` dan `TimeField` untuk memilih tim dan jam.
- **Tab dan Form Pertandingan** (`ea1464f`, `94827ec`, `2142fff`, `153a508`): Tab Pertandingan dengan pencarian dan filter status, form tambah dan ubah dengan input dan koreksi skor, hapus dengan konfirmasi, dan tampilan khusus panitia pemilik.
- **Dokumentasi** (`886b1d0`): Pembaruan README.

### 🗓️ Rencana

Pertemuan 14: klasemen otomatis dan pengumuman. Pertemuan 15: ekspor CSV, berkas tersimpan, dan logo tim lokal. Pertemuan 16: pengujian, perbaikan, dan finalisasi dokumentasi.

## 5. Tangkapan Layar

| Login | Beranda |
|---|---|
| ![Login](docs/login.png) | ![Beranda](docs/beranda.png) |

| Detail Turnamen | Tim |
|---|---|
| ![Detail Turnamen](docs/detail-turnamen.png) | ![Tim](docs/tim.png) |

| Daftar Akun Panitia | Daftar Akun Peserta | Profil |
|---|---|---|
| ![Daftar Panitia](docs/daftar-akun-panitia.png) | ![Daftar Peserta](docs/daftar-akun-peserta.png) | ![Profil](docs/profile.png) |

(Tambahkan screenshot Tab Pertandingan dan Form Pertandingan di folder `docs/`, lalu tautkan di sini, misalnya `![Pertandingan](docs/pertandingan.png)`.)
