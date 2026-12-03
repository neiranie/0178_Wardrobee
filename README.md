# Wardrobee – Lemari Digital dan Jadwal Outfit

Aplikasi Android untuk mencatat pakaian yang kamu punya dan merencanakan outfit harian.

Repository API: https://github.com/neiranie/0178_API_Wardrobee

## Teknologi

| Komponen | Versi |
|---|---|
| Android Studio | Quail 4 (2026.1.4) |
| Android (minimum) | Android 7.0 (API 24) |
| Kotlin | 2.2.10 |
| Jetpack Compose | BOM 2026.02.01 |
| Navigation Compose | 2.10.2 |
| ViewModel | 2.11.1 |
| Retrofit dan OkHttp | 3.0.0 dan 5.5.1 |
| DataStore | 1.3.0 |
| Backend | Supabase (database, login, dan REST API) |

## Cara Menjalankan

1. Download (clone) repository ini, lalu buka di Android Studio.
2. Buka file `local.properties`, lalu tambahkan dua baris ini. File ini tidak ikut di-upload ke GitHub.
   ```
   SUPABASE_URL=https://xxxxx.supabase.co
   SUPABASE_KEY=publishable_key_supabase
   ```
3. Klik **Sync Now**, lalu jalankan aplikasi di emulator atau HP Android minimal versi 7.0.

## Status Fitur

| No | Fitur | Status |
|---|---|---|
| 1 | Login dan Register | Belum |
| 2 | Pindah halaman, Home, dan Profile | Belum |
| 3 | Kelola Pakaian | Belum |
| 4 | Kelola Kategori | Belum |
| 5 | Kelola Outfit | Belum |
| 6 | Kelola Jadwal Outfit | Belum |
| 7 | Kelola Wishlist | Belum |
| 8 | Simpan dan baca jadwal outfit ke file | Belum |
| 9 | Manage Users (khusus Admin) | Belum |

Status diisi dengan: Belum, Proses, atau Selesai. "Kelola" berarti bisa tambah, lihat, ubah, hapus, dan cari data.

## Progress Mingguan

Daftar pekerjaan setiap minggu. Kode di dalam kurung adalah kode commit di GitHub.

### Minggu 1 (11–17 November 2026)
- **Membuat project** (`4996153`): membuat project baru di Android Studio.

### Minggu 2 (18–24 November 2026)
- **Merapikan repository** (`a412125`, `bc62c86`): mengatur file yang tidak perlu di-upload ke GitHub.
- **Membuat README** (`f8ad6d8`): menambahkan tabel status fitur.

### Minggu 3 (25 November – 1 Desember 2026)
- **Memperbarui README** (`da84a89`): menambahkan daftar teknologi dan progres mingguan.
- Menyusun dokumen SRS (Wardrobee_SRS_0178).

### Minggu 4 (2–8 Desember 2026)
- **Menambah library** (`HASH1`): menambahkan library untuk pindah halaman, menyimpan data di HP, dan mengambil data dari internet.
- **Izin internet** (`HASH2`): memberi izin aplikasi untuk memakai internet.
- **Menyimpan kunci Supabase** (`HASH3`): alamat dan kunci Supabase disimpan di `local.properties` supaya tidak ikut ter-upload.
- Membuat project Supabase dan mematikan konfirmasi email saat daftar akun.