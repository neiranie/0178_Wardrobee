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
- **Perbaikan BuildConfig** (`KODE`): mengaktifkan BuildConfig supaya alamat dan kunci Supabase terbaca.
- **Validasi input** (`KODE`): mengecek nama, email, dan password sebelum dikirim.
- **Repository login** (`KODE`): mengatur daftar akun, login, logout, dan pengambilan profil.
- **Wadah objek** (`KODE`): membuat objek koneksi sekali dan memakainya bersama di semua layar.
- **Login** (`KODE`, `KODE`): membuat ViewModel dan layar Login.
- **Register** (`KODE`): membuat ViewModel Register.