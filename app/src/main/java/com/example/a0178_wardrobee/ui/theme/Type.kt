package com.example.a0178_wardrobee.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Ukuran dan ketebalan huruf yang dipakai di seluruh aplikasi.
// Semua layar memakai gaya dari sini supaya ukuran teksnya seragam.
// Judul dibuat tebal (ExtraBold/Bold) supaya terasa seperti gaya komik.
// - headlineMedium : nama di header Home dan Profile (26sp)
// - headlineSmall  : judul besar Login/Register dan angka ringkasan (24sp)
// - titleLarge     : judul header setiap layar dan judul dialog (20sp)
// - titleMedium    : judul kartu, nama data di daftar, judul bagian (16sp)
// - titleSmall     : label kolom form (14sp)
// - bodyLarge      : isi kolom form (16sp)
// - bodyMedium     : teks biasa dan keterangan (14sp)
// - bodySmall      : teks kecil, pesan error, dan catatan (12sp)
// - labelLarge     : teks tombol (16sp)
// - labelMedium    : teks chip (12sp)
// - labelSmall     : teks menu bawah (12sp)
private val AppFont = FontFamily.Default

val Typography = Typography(
    headlineMedium = TextStyle(
        fontFamily = AppFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 26.sp,
        lineHeight = 32.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = AppFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    titleLarge = TextStyle(
        fontFamily = AppFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = AppFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = AppFont,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = AppFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = AppFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = AppFont,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 16.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = AppFont,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = AppFont,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)