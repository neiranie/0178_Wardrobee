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
| ViewModel | 2.10.0 |
| Retrofit dan OkHttp | 3.0.0 dan 5.5.1 |
| DataStore | 1.3.0 |
| Backend | Supabase (database, login, dan REST API) |

## Cara Menjalankan

1. Download (clone) repository ini, lalu buka di Android Studio.
2. Siapkan backend lebih dulu sesuai petunjuk di repository API.
3. Buka file `local.properties`, lalu tambahkan dua baris ini. File ini tidak ikut di-upload ke GitHub.
   ```
   SUPABASE_URL=https://xxxxx.supabase.co
   SUPABASE_KEY=publishable_key_supabase
   ```
4. Klik **Sync Now**, lalu jalankan aplikasi di emulator atau HP Android minimal versi 7.0.

## Status Fitur

| No | Fitur | Status |
|---|---|---|
| 1 | Login dan Register | Selesai |
| 2 | Pindah halaman, Home, dan Profile | Selesai |
| 3 | Kelola Pakaian | Selesai |
| 4 | Kelola Kategori | Selesai |
| 5 | Kelola Outfit | Selesai |
| 6 | Kelola Jadwal Outfit | Selesai |
| 7 | Kelola Wishlist | Selesai |
| 8 | Simpan dan baca jadwal outfit ke file | Selesai |
| 9 | Manage Users (khusus Admin) | Selesai |

Status diisi dengan: Belum, Proses, atau Selesai. "Kelola" berarti bisa tambah, lihat, ubah, hapus, dan cari data (CRUDS).

Pencarian di setiap halaman:

| Halaman | Dicari berdasarkan | Filter |
|---|---|---|
| Clothes | Nama atau warna | - |
| Categories | Nama | - |
| Outfits | Nama | Tema |
| Schedule | Acara atau nama outfit | - |
| Wishlist | Nama | Status |
| Manage Users | Nama atau email | - |

## Progress Mingguan

Minggu dihitung dari Kamis ke Kamis. Kode di dalam kurung adalah kode commit di GitHub.

### Minggu 1 (6–12 November 2026)
Dibuat tanggal 11 November 2026
- **Membuat project** (`4996153`): membuat project baru di Android Studio.

### Minggu 2 (13–19 November 2026)
Dibuat tanggal 19 November 2026
- **Merapikan repository** (`a412125`, `bc62c86`): mengatur file yang tidak perlu di-upload ke GitHub.
- **Membuat README** (`f8ad6d8`): menambahkan tabel status fitur.

### Minggu 3 (20–26 November 2026)
Dibuat tanggal 26 November 2026
- **Memperbarui README** (`da84a89`): menambahkan daftar teknologi dan progres mingguan.
- **Menyusun dokumen SRS** (Wardrobee_SRS_0178): menyusun kebutuhan aplikasi, diagram, dan rancangan database.

### Minggu 4 (27 November – 3 Desember 2026)
Dibuat tanggal 3 Desember 2026
- **Menambah library** (`5f3c585`): menambahkan library untuk pindah halaman, menyimpan data di HP, dan mengambil data dari internet.
- **Izin internet** (`06502e0`): memberi izin aplikasi untuk memakai internet.
- **Menyimpan kunci Supabase** (`693ad3e`): alamat dan kunci Supabase disimpan di `local.properties` supaya tidak ikut ter-upload.
- **Membuat project Supabase**: membuat project Supabase dan mematikan konfirmasi email saat daftar akun.
- **Memperbarui README** (`3effa0c`): menambahkan cara menjalankan aplikasi dan versi teknologi.

### Minggu 5 (4–10 Desember 2026)
Dibuat tanggal 6 Desember 2026
- **Model data** (`f5a9873`, `129f1b4`, `20de308`, `600e1c8`, `143aff8`, `78a75bf`): membuat cetakan data untuk 7 tabel database (pengguna, kategori, pakaian, outfit, jadwal, dan wishlist).
- **Model login** (`680fb1d`): membuat cetakan data untuk login, daftar akun, dan token.
- **Memperbarui README** (`2d2c35d`): menambahkan progres Minggu 5.

### Minggu 6 (11–17 Desember 2026)
Dibuat tanggal 16 Desember 2026
- **Penyimpanan token** (`83b4406`): menyimpan token login dan ID pengguna di HP.
- **Endpoint login** (`8167653`): menambahkan alamat untuk daftar akun, login, refresh token, dan logout.
- **Endpoint data** (`ba58b6b`): menambahkan alamat untuk kategori, pakaian, outfit, jadwal, wishlist, dan profil.
- **Header otomatis** (`3b5b7b5`): setiap permintaan otomatis membawa kunci API dan token.
- **Perbarui token** (`f814bf8`): token yang kedaluwarsa diperbarui otomatis, dan sesi dihapus kalau gagal.
- **Klien API** (`dd46aeb`): menyatukan semua bagian koneksi ke Supabase.
- **Memperbarui README** (`b390569`): menambahkan progres Minggu 6.
- **Perbaikan build** (`c079d36`): memperbaiki sebagian error pada klien API.

### Minggu 7 (18–24 Desember 2026)
Dibuat tanggal 24 Desember 2026
- **Validasi input** (`8426768`): mengecek nama, email, dan password sebelum dikirim.
- **Repository login** (`e11ae4d`): mengatur daftar akun, login, logout, dan pengambilan profil.
- **Wadah objek** (`3d07d1d`): membuat objek koneksi sekali dan memakainya bersama di semua layar.
- **Register** (`bf8da01`): membuat ViewModel Register.
- **Memperbarui README** (`746b9b5`): menambahkan progres Minggu 7.

### Minggu 8 (25–30 Desember 2026)
Dibuat tanggal 30 Desember 2026
- **Menyelesaikan fitur aplikasi** (`16610f6`):
  - Mengaktifkan BuildConfig supaya alamat dan kunci Supabase terbaca, lalu memperbaiki pengaturan build.
  - Membuat layar Login dan Register.
  - Membuat menu bawah, layar Home (sapaan, outfit hari ini, dan jumlah data), dan layar Profile dengan tombol Logout.
  - Membuat fitur tambah, lihat, ubah, dan hapus untuk Pakaian, Kategori, Outfit, Jadwal Outfit, dan Wishlist.
  - Menambahkan pencarian pakaian berdasarkan nama.
  - Menyimpan jadwal outfit ke file di HP dan menampilkan isi file tersebut.
  - Membuat halaman Manage Users untuk Admin (mengubah role User dan Admin).
  - Menampilkan pesan error yang jelas, misalnya saat data masih dipakai di tempat lain atau sesi sudah berakhir.
- **Perbaikan tampilan, validasi, dan pencarian** (`KODE`):
  - Menyeragamkan tampilan semua halaman (warna, ukuran teks, jarak, tombol, dan kartu) dengan gaya komik biru.
  - Memperbaiki validasi input, misalnya tanggal jadwal tidak bisa memilih hari yang sudah lewat dan dibatasi sampai 31 Desember tahun depan.
  - Menambahkan kolom cari di halaman Categories, Outfits, Schedule, Wishlist, dan Manage Users, filter tema di Outfits, filter status di Wishlist, serta pencarian pakaian berdasarkan warna.
  - Tombol "Open File" diganti menjadi "Read from File".
- **Memperbarui README**: menambahkan progres Minggu 8, status fitur, tabel pencarian, dan cara menjalankan aplikasi.