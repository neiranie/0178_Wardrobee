package com.example.a0178_wardrobee.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ===== Warna biru (warna utama aplikasi) =====
val Blue600 = Color(0xFF3F5BD9)   // biru utama: tombol, header, menu bawah, ikon aktif
val Blue700 = Color(0xFF2E45B5)   // biru gelap: teks di atas biru muda, ujung gradasi header
val Blue400 = Color(0xFF5570E3)   // biru sedikit terang: awal gradasi header
val Blue100 = Color(0xFFBFD4FF)   // biru muda: kotak ikon, chip, pilihan yang aktif
val BlueSoft = Color(0xFFE3ECFF)  // biru sangat muda: tombol nonaktif dan data lama (jadwal lewat)
val Blue50 = Color(0xFFF3F7FF)    // latar belakang semua layar

// ===== Warna permukaan =====
val White = Color(0xFFFFFFFF)     // kartu, dialog, dan kolom form
val FieldFill = Color(0xFFFFFFFF) // isi kolom form
val BorderSoft = Color(0xFFBFD4FF) // garis pemisah tipis antar menu

// ===== Warna garis komik dan teks =====
val Ink = Color(0xFF17214D)       // garis tepi tebal dan bayangan gaya komik
val TextDark = Color(0xFF17214D)  // judul dan isi utama
val TextGray = Color(0xFF4E5A85)  // keterangan (abu kebiruan, tetap jelas dibaca di atas putih)

// ===== Warna merah =====
// Dipakai untuk tombol dan ikon hapus, serta pesan error di form
val ErrorRed = Color(0xFFD6304A)
val ErrorRedLight = Color(0xFFFFE1E6)

// ===== Gradasi =====
// Gradasi header di semua layar (atas ke bawah), dibuat halus supaya tetap terlihat biru utama
val HeaderGradient = Brush.verticalGradient(listOf(Blue400, Blue600))