package com.example.a0178_wardrobee.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp

// Ukuran jarak, garis, bayangan, dan sudut yang dipakai di semua layar supaya tampilannya konsisten
object Dimens {
    // ===== Jarak =====
    val ScreenPadding = 20.dp      // jarak isi layar dari tepi kiri dan kanan
    val CardPadding = 16.dp        // jarak isi kartu dari tepi kartu
    val ItemSpacing = 14.dp        // jarak antar kartu (sedikit lebih lebar supaya bayangan tidak menempel)
    val FieldSpacing = 14.dp       // jarak antar kolom form
    val HeaderTopSpacing = 16.dp   // jarak judul header dari status bar (supaya tidak mepet)
    val ListBottomPadding = 110.dp // ruang kosong di bawah daftar supaya tidak tertutup tombol +

    // ===== Ukuran komponen =====
    val ButtonHeight = 56.dp       // tinggi tombol utama (dibuat besar supaya mudah ditekan)
    val IconBoxSize = 46.dp        // ukuran kotak ikon di kartu daftar
    val FabSize = 60.dp            // ukuran tombol + di kanan bawah

    // ===== Gaya komik: garis tepi tebal dan bayangan tegas =====
    val BorderWidth = 2.dp         // tebal garis tepi kartu, tombol, dan kolom
    val HeaderLineWidth = 3.dp     // tebal garis di bawah header dan di atas menu bawah
    val ShadowOffset = 4.dp        // jarak bayangan ke kanan bawah untuk kartu dan tombol
    val SmallShadowOffset = 2.dp   // bayangan untuk komponen kecil (tombol ikon, chip pilihan)

    // ===== Bentuk sudut =====
    // Header dibuat rata (tanpa sudut melengkung), lalu diberi garis tebal di bawahnya
    val HeaderShape = RectangleShape
    val CardShape = RoundedCornerShape(20.dp)
    val FieldShape = RoundedCornerShape(14.dp)
    val ButtonShape = RoundedCornerShape(16.dp)
    val IconBoxShape = RoundedCornerShape(14.dp)
    val DialogShape = RoundedCornerShape(24.dp)
    val PillShape = RoundedCornerShape(50)
}