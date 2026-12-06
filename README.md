# 0230_TurnamenKu

Aplikasi Android **TurnamenKu** untuk mengelola turnamen olahraga dan e-sport skala kampus: turnamen, tim, pemain,
pertandingan, dan klasemen. Dibuat untuk mata kuliah Pengembangan Aplikasi Mobile (tema Hiburan), mengikuti dokumen
SRS TurnamenKu.

| | |
|---|---|
| Mahasiswa | Jovan Razan Praditya |
| NIM | 20240140230 |
| Kampus | Universitas Muhammadiyah Yogyakarta |
| Dosen | Haris Setyawan, S.T., M.Eng. |
| Repository API | `0230_API_TurnamenKu` |

## Teknologi

Kotlin, Jetpack Compose (Material 3), arsitektur MVVM (ViewModel dan StateFlow), Navigation Compose,
Retrofit dan OkHttp, kotlinx-serialization, DataStore Preferences. Aplikasi memakai satu `NavHost`
dan rute dalam `enum class AppRoute`.

## Cara menjalankan

1. Jalankan API lebih dulu (lihat README `0230_API_TurnamenKu`).
2. Buka project di Android Studio, lalu Sync Gradle.
3. Atur alamat server di `data/remote/NetworkModule.kt` pada `NetworkConfig.BASE_URL`:
   - Emulator: `http://10.0.2.2:3000/`
   - Emulator dengan `adb reverse tcp:3000 tcp:3000`: `http://localhost:3000/`
   - HP fisik (satu Wi-Fi dengan laptop): `http://<IP laptop>:3000/`
4. Jalankan aplikasi. Akun contoh (password `password123`): `panitia@turnamenku.test` dan `peserta@turnamenku.test`.

Jika aplikasi tidak bisa terhubung, pastikan API berjalan dan port 3000 diizinkan di Windows Firewall.

## Fitur yang sudah ada

- Register dan Login, sesi tersimpan di DataStore, refresh token otomatis, Profil dan Logout
- Beranda: daftar turnamen, pencarian, filter status, tarik untuk refresh
- Turnamen: tambah, ubah, hapus, dan detail (khusus panitia pemilik)
- Tim dan Pemain: daftar, cari, tambah, ubah, hapus
- Tampilan berbeda per peran: tombol kelola hanya muncul untuk panitia

## Struktur kode

```
data/local       SessionStore (DataStore)
data/remote      DTO, ApiService, NetworkModule (interceptor dan refresh token)
data/repository  AuthRepository, TurnamenRepository, TimRepository
ui/navigation    AppRoute, AppNavHost
ui/components    komponen yang dipakai ulang (form, dialog hapus, pencarian, status memuat/kosong/gagal, ikon)
ui/auth ui/home ui/turnamen ui/tim ui/pemain ui/profile   layar dan ViewModel
```

## Progres mingguan

| Pertemuan | Fitur | Commit |
|---|---|---|
| 9 | Setup project, dependensi, struktur paket, kerangka navigasi | 25c5178, 1780d74, 1f99bb9 |
| 10 | Register, Login, JWT, refresh token otomatis, Profil dan Logout | 0d33996, 61d8952, 3eb279f, 3209585, 391506c, feeeb02, 65ab57d, cf7ca3f, b4be8d0 |
| 11 | Turnamen: daftar, cari, filter, tambah, ubah, hapus, detail | 6fc5b94, bfe3741, e00b9dd |
| 12 | Tim dan Pemain: daftar, cari, tambah, ubah, hapus | 7a204dc, 1c6ee3a, 0db24c8 |
| 13 | Pertandingan dan input skor | belum |
| 14 | Klasemen otomatis dan Pengumuman | belum |
| 15 | Ekspor CSV, Berkas Tersimpan, logo tim lokal | belum |
| 16 | Pengujian, perbaikan, finalisasi dokumentasi | belum |

## Tangkapan layar

| Login | Beranda |
|---|---|
| ![Login](docs/login.png) | ![Beranda](docs/beranda.png) |

| Detail Turnamen | Tim |
|---|---|
| ![Detail Turnamen](docs/detail-turnamen.png) | ![Tim](docs/tim.png) |

| Daftar Akun Panitia | Daftar Akun Peserta | Profil |
|---|---|---|
| ![Daftar Panitia](docs/daftar-akun-panitia.png) | ![Daftar Peserta](docs/daftar-akun-peserta.png) | ![Profil](docs/profile.png) |
