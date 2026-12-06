# 0230_TurnamenKu

Aplikasi Android **TurnamenKu**: manajemen turnamen olahraga dan e-sport skala kampus
(Pengembangan Aplikasi Mobile 2026, tema Hiburan). Dibangun dengan Kotlin, Jetpack Compose
(Material 3), MVVM, Navigation Compose, Retrofit, dan DataStore. Backend ada di repository
`0230_API_TurnamenKu`.

- Mahasiswa: Jovan Razan Praditya (NIM 20240140230), Universitas Muhammadiyah Yogyakarta

## Cara menjalankan

1. Jalankan API terlebih dahulu (lihat README `0230_API_TurnamenKu`).
2. Buka project ini di Android Studio, lalu Sync Gradle.
3. Alamat server diatur di `data/remote/NetworkModule.kt` (`NetworkConfig.BASE_URL`):
   - Emulator: `http://10.0.2.2:3000/` (bawaan)
   - Perangkat fisik: `http://<IP laptop>:3000/` (satu jaringan Wi-Fi)
4. Jalankan pada emulator atau perangkat. Masuk dengan akun uji dari `seed.sql`
   (`panitia@turnamenku.test` atau `peserta@turnamenku.test`, password `password123`).

## Struktur kode

```
data/local       SessionStore (DataStore: token dan data sesi)
data/remote      DTO, ApiService (Retrofit), NetworkModule (interceptor dan refresh token otomatis)
data/repository  AuthRepository, TurnamenRepository, TimRepository
ui/navigation    AppRoute (enum rute), AppNavHost (satu NavHost)
ui/components    komponen reusable: form, dialog hapus, pencarian, keadaan memuat/kosong/gagal
ui/auth ui/home ui/turnamen ui/tim ui/pemain ui/profile   layar dan ViewModel
```

## Progres mingguan

| Pertemuan | Fitur | Hash commit |
|---|---|---|
| 9 | Setup project, dependensi, tema, struktur paket, kerangka navigasi | (isi setelah commit) |
| 10 | Register, Login, JWT, refresh token otomatis, sesi di DataStore, Profil dan Logout | (isi) |
| 11 | Turnamen: daftar, cari, filter status, tambah, ubah, hapus, detail | (isi) |
| 12 | Tim dan Pemain: daftar, cari, tambah, ubah, hapus | (isi) |
| 13 | Pertandingan dan input skor | |
| 14 | Klasemen otomatis dan Pengumuman | |
| 15 | Ekspor CSV, Berkas Tersimpan, logo tim lokal, penyempurnaan UI | |
| 16 | Pengujian, perbaikan, finalisasi dokumentasi | |
