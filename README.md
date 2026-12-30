# Wardrobee: Lemari Digital dan Jadwal Outfit

Wardrobee membantu kamu mencatat pakaian yang kamu punya, memadukannya menjadi outfit, lalu menjadwalkan outfit untuk tanggal tertentu.

Kode backend (API) ada di repository terpisah: https://github.com/neiranie/0178_API_Wardrobee

## Fitur Utama

- Daftar akun dan login. Ada dua peran pengguna: User dan Admin.
- Mencatat pakaian beserta kategorinya.
- Memadukan beberapa pakaian menjadi satu outfit.
- Menjadwalkan outfit untuk tanggal tertentu, lalu menyimpan jadwal itu ke file di HP.
- Mencatat barang yang ingin kamu beli (wishlist).
- Admin bisa mengubah peran pengguna lain dari User ke Admin, atau sebaliknya.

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

1. Clone (unduh) repository ini, lalu buka foldernya di Android Studio.
2. Siapkan backend lebih dulu. Petunjuknya ada di repository API.
3. Buka file `local.properties` di folder utama project, lalu tambahkan dua baris ini. Git tidak meng-upload file ini, jadi kunci Supabase kamu tetap aman.
   ```
   SUPABASE_URL=https://xxxxx.supabase.co
   SUPABASE_KEY=publishable_key_supabase
   ```
4. Klik **Sync Now**, lalu jalankan aplikasi di emulator atau HP dengan Android 7.0 ke atas.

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

Pilihan status: Belum, Proses, atau Selesai.
"Kelola" artinya kamu bisa menambah, melihat, mengubah, menghapus, dan mencari data (CRUDS).

## Cara Mencari Data

Setiap halaman daftar punya kolom cari. Dua halaman juga punya tombol filter.

| Halaman | Kamu bisa mencari berdasarkan | Filter |
|---|---|---|
| Clothes | Nama atau warna | - |
| Categories | Nama | - |
| Outfits | Nama | Tema |
| Schedule | Nama acara atau nama outfit | - |
| Wishlist | Nama | Status |
| Manage Users | Nama atau email | - |

## Progress Mingguan

Satu minggu dihitung dari Kamis sampai Kamis berikutnya. Kode di dalam tanda kurung adalah kode commit di GitHub, jadi kamu bisa mengecek setiap pekerjaan.

### Minggu 1 (6 - 12 November 2026)
Ditulis: 11 November 2026
- **Membuat project** (`4996153`): membuat project Android baru di Android Studio.

### Minggu 2 (13 - 19 November 2026)
Ditulis: 19 November 2026
- **Merapikan repository** (`a412125`, `bc62c86`): mengatur file yang tidak perlu di-upload ke GitHub.
- **Membuat README** (`f8ad6d8`): menulis README pertama yang berisi tabel status fitur.

### Minggu 3 (20 - 26 November 2026)
Ditulis: 26 November 2026
- **Memperbarui README** (`da84a89`): menambahkan daftar teknologi dan progres mingguan.
- **Menyusun dokumen SRS** (Wardrobee_SRS_0178): menulis kebutuhan aplikasi, diagram, dan rancangan database.

### Minggu 4 (27 November - 3 Desember 2026)
Ditulis: 3 Desember 2026
- **Menambah library** (`5f3c585`): memasang library untuk pindah halaman, menyimpan data di HP, dan mengambil data dari internet.
- **Izin internet** (`06502e0`): mengizinkan aplikasi memakai internet.
- **Menyimpan kunci Supabase** (`693ad3e`): menaruh alamat dan kunci Supabase di `local.properties`, supaya kunci itu tidak ikut ter-upload.
- **Membuat project Supabase**: membuat project di Supabase dan mematikan konfirmasi email, jadi pengguna bisa langsung login setelah daftar.
- **Memperbarui README** (`3effa0c`): menambahkan cara menjalankan aplikasi dan versi teknologi.

### Minggu 5 (4 - 10 Desember 2026)
Ditulis: 6 Desember 2026
- **Model data** (`f5a9873`, `129f1b4`, `20de308`, `600e1c8`, `143aff8`, `78a75bf`): membuat kelas data untuk 7 tabel database: pengguna, kategori, pakaian, outfit, isi outfit, jadwal, dan wishlist.
- **Model login** (`680fb1d`): membuat kelas data untuk login, daftar akun, dan token.
- **Memperbarui README** (`2d2c35d`): menambahkan progres Minggu 5.

### Minggu 6 (11 - 17 Desember 2026)
Ditulis: 16 Desember 2026
- **Penyimpanan token** (`83b4406`): menyimpan token login dan ID pengguna di HP, supaya pengguna tidak perlu login ulang setiap membuka aplikasi.
- **Endpoint login** (`8167653`): menulis alamat API untuk daftar akun, login, memperbarui token, dan logout.
- **Endpoint data** (`ba58b6b`): menulis alamat API untuk kategori, pakaian, outfit, jadwal, wishlist, dan profil.
- **Header otomatis** (`3b5b7b5`): aplikasi menempelkan kunci API dan token ke setiap permintaan ke server.
- **Memperbarui token** (`f814bf8`): saat token habis masa berlakunya, aplikasi meminta token baru. Kalau gagal, aplikasi menghapus sesi dan pengguna login lagi.
- **Klien API** (`dd46aeb`): mengumpulkan semua pengaturan koneksi ke Supabase di satu tempat.
- **Memperbarui README** (`b390569`): menambahkan progres Minggu 6.
- **Perbaikan build** (`c079d36`): memperbaiki sebagian error pada klien API.

### Minggu 7 (18 - 24 Desember 2026)
Ditulis: 24 Desember 2026
- **Validasi input** (`8426768`): mengecek nama, email, dan password sebelum aplikasi mengirimnya ke server.
- **Repository login** (`e11ae4d`): membuat kode yang mengurus daftar akun, login, logout, dan pengambilan profil.
- **Wadah objek** (`3d07d1d`): membuat objek koneksi satu kali, lalu semua layar memakai objek yang sama.
- **Register** (`bf8da01`): membuat ViewModel (pengatur data) untuk layar daftar akun.
- **Memperbarui README** (`746b9b5`): menambahkan progres Minggu 7.

### Minggu 8 (25 - 30 Desember 2026)
Ditulis: 30 Desember 2026
- **Menyelesaikan fitur aplikasi** (`16610f6`): membuat layar Login, Register, Home, Profile, dan Manage Users, serta fitur tambah, lihat, ubah, dan hapus untuk Pakaian, Kategori, Outfit, Jadwal, dan Wishlist, termasuk simpan jadwal ke file.
- **Perbaikan tampilan, validasi, dan pencarian** (`ea13764`): menyamakan tampilan semua halaman, memperbaiki validasi tanggal, dan menambahkan kolom cari serta filter di semua halaman daftar.
- **Memperbarui README**: menulis ulang README dengan bahasa yang lebih mudah dipahami.