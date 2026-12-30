package com.example.a0178_wardrobee.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Fungsi bantu untuk format tanggal dan harga
object Formatters {

    // Format tanggal di database Supabase, contoh: 2026-12-30
    private const val DB_PATTERN = "yyyy-MM-dd"

    // Tanggal hari ini dalam format database (zona waktu HP)
    fun today(): String =
        SimpleDateFormat(DB_PATTERN, Locale.US).format(Date())

    // Tanggal besok dalam format database
    fun tomorrow(): String = daysFromToday(1)

    // Batas terjauh tanggal jadwal: 31 Desember tahun depan, contoh: hari ini 2026-12-30 -> 2027-12-31.
    // Dipilih akhir tahun (bukan tepat 365 hari) supaya di kalender tidak ada tanggal
    // yang tiba-tiba tidak bisa dipilih di tengah bulan Desember tahun depan.
    fun maxScheduleDate(): String = "${maxScheduleYear()}-12-31"

    // Tahun terakhir yang boleh dipilih untuk jadwal (tahun ini + 1)
    fun maxScheduleYear(): Int = currentYear() + 1

    // Tahun sekarang menurut jam HP, contoh: 2026
    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    // Tanggal n hari dari hari ini, contoh: daysFromToday(1) = besok
    private fun daysFromToday(days: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, days)
        return SimpleDateFormat(DB_PATTERN, Locale.US).format(calendar.time)
    }

    // DatePicker mengembalikan waktu dalam milidetik (zona UTC), diubah ke yyyy-MM-dd
    fun millisToDbDate(millis: Long): String =
        SimpleDateFormat(DB_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Date(millis))

    // Kebalikan dari millisToDbDate, dipakai untuk mengisi DatePicker dan membatasi pilihan tanggal
    fun dbDateToMillis(date: String): Long? = try {
        SimpleDateFormat(DB_PATTERN, Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.parse(date)?.time
    } catch (e: Exception) {
        null
    }

    // Tanggal untuk ditampilkan, contoh: Wed, 30 Dec 2026
    fun displayDate(date: String): String = format(date, "EEE, dd MMM yyyy") ?: date

    // Angka tanggal saja, contoh: 30 (untuk kotak tanggal di daftar jadwal)
    fun dayOfMonth(date: String): String = format(date, "dd") ?: "-"

    // Nama bulan singkat, contoh: DEC
    fun monthShort(date: String): String = format(date, "MMM")?.uppercase(Locale.US) ?: "-"

    // Mengubah yyyy-MM-dd ke pola lain. Mengembalikan null kalau tanggal tidak valid
    private fun format(date: String, pattern: String): String? = try {
        val parsed = SimpleDateFormat(DB_PATTERN, Locale.US).parse(date)
        parsed?.let { SimpleDateFormat(pattern, Locale.US).format(it) }
    } catch (e: Exception) {
        null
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