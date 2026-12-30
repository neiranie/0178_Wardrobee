package com.example.a0178_wardrobee.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Fungsi bantu untuk format tanggal dan harga
object Formatters {

    // Format tanggal di database Supabase, contoh: 2026-12-30
    private const val DB_PATTERN = "yyyy-MM-dd"

    // Tanggal hari ini dalam format database
    fun today(): String =
        SimpleDateFormat(DB_PATTERN, Locale.US).format(Date())

    // DatePicker mengembalikan waktu dalam milidetik (zona UTC), diubah ke yyyy-MM-dd
    fun millisToDbDate(millis: Long): String =
        SimpleDateFormat(DB_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(millis))

    // Kebalikan dari millisToDbDate, dipakai untuk mengisi DatePicker saat edit jadwal
    fun dbDateToMillis(date: String): Long? = try {
        SimpleDateFormat(DB_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.parse(date)?.time
    } catch (e: Exception) {
        null
    }

    // Tanggal untuk ditampilkan, contoh: Wed, 30 Dec 2026
    fun displayDate(date: String): String = try {
        val parsed = SimpleDateFormat(DB_PATTERN, Locale.US).parse(date)
        if (parsed == null) date else SimpleDateFormat("EEE, dd MMM yyyy", Locale.US).format(parsed)
    } catch (e: Exception) {
        date
    }

    // Harga dalam Rupiah, contoh: Rp 150.000
    fun rupiah(value: Double): String {
        val format = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
        format.maximumFractionDigits = 0
        return "Rp ${format.format(value)}"
    }

    // Harga untuk diisi ke kolom form tanpa ".0", contoh: 150000
    fun priceInput(value: Double): String =
        if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
}