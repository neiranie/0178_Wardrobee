package com.example.a0178_wardrobee.util

import android.util.Patterns

// Pengecekan isi form sebelum data dikirim ke server.
// Setiap fungsi mengembalikan pesan error, atau null kalau isinya sudah benar.
object Validation {

    // ===== Batas panjang setiap kolom (dipakai juga di layar supaya tidak bisa diketik lebih) =====
    const val PERSON_NAME_MAX = 50
    const val EMAIL_MAX = 100
    const val PASSWORD_MIN = 6       // batas bawaan Supabase
    const val PASSWORD_MAX = 72
    const val NAME_MAX = 50          // nama pakaian, outfit, wishlist
    const val CATEGORY_MAX = 30
    const val COLOR_MAX = 30
    const val SIZE_MAX = 10
    const val EVENT_MAX = 50
    const val NOTES_MAX = 200
    const val PRICE_MAX_DIGITS = 9
    const val PRICE_MAX = 100_000_000L
    private const val TEXT_MIN = 2

    // Huruf (termasuk huruf beraksen), spasi, titik, petik, dan tanda hubung
    private val PERSON_NAME_REGEX = Regex("^[\\p{L} .'-]+$")
    // Huruf, spasi, tanda hubung, dan garis miring, contoh: "Biru Muda", "Hitam/Putih"
    private val COLOR_REGEX = Regex("^[\\p{L} /-]+$")
    // Huruf, angka, spasi, titik, dan tanda hubung, contoh: "M", "XL", "30", "40.5"
    private val SIZE_REGEX = Regex("^[A-Za-z0-9 .-]+$")

    // Nama pengguna saat Register: wajib, 2-50 karakter, hanya huruf
    fun validatePersonName(nama: String): String? {
        val value = nama.trim()
        return when {
            value.isEmpty() -> "Name is required"
            value.length < TEXT_MIN -> "Name must be at least $TEXT_MIN characters"
            value.length > PERSON_NAME_MAX -> "Name must be at most $PERSON_NAME_MAX characters"
            !PERSON_NAME_REGEX.matches(value) -> "Name can only contain letters"
            else -> null
        }
    }

    // Email wajib diisi dan formatnya harus benar, contoh: nama@email.com
    fun validateEmail(email: String): String? {
        val value = email.trim()
        return when {
            value.isEmpty() -> "Email is required"
            value.length > EMAIL_MAX -> "Email is too long"
            !Patterns.EMAIL_ADDRESS.matcher(value).matches() -> "Invalid email format"
            else -> null
        }
    }

    // Untuk Register: 6-72 karakter, wajib berisi huruf dan angka
    fun validatePassword(password: String): String? = when {
        password.isEmpty() -> "Password is required"
        password.length < PASSWORD_MIN -> "Password must be at least $PASSWORD_MIN characters"
        password.length > PASSWORD_MAX -> "Password must be at most $PASSWORD_MAX characters"
        password.any { it.isWhitespace() } -> "Password cannot contain spaces"
        password.none { it.isLetter() } || password.none { it.isDigit() } ->
            "Password must contain letters and numbers"
        else -> null
    }

    // Untuk Login: cukup dicek tidak kosong
    fun validateLoginPassword(password: String): String? =
        if (password.isEmpty()) "Password is required" else null

    // Kolom teks wajib dengan panjang 2 sampai max karakter,
    // contoh: validateText(nama, "Outfit name", Validation.NAME_MAX)
    fun validateText(value: String, fieldName: String, max: Int): String? {
        val text = value.trim()
        return when {
            text.isEmpty() -> "$fieldName is required"
            text.length < TEXT_MIN -> "$fieldName must be at least $TEXT_MIN characters"
            text.length > max -> "$fieldName must be at most $max characters"
            text.none { it.isLetterOrDigit() } -> "$fieldName must contain letters or numbers"
            else -> null
        }
    }

    // Kolom yang boleh kosong (catatan), tapi tetap ada batas panjang
    fun validateOptional(value: String, fieldName: String, max: Int): String? =
        if (value.trim().length > max) "$fieldName must be at most $max characters" else null

    // Nama kategori: wajib, 2-30 karakter, dan belum dipakai kategori lain (huruf besar/kecil dianggap sama)
    fun validateCategoryName(nama: String, otherNames: List<String>): String? {
        val error = validateText(nama, "Category name", CATEGORY_MAX)
        if (error != null) return error
        val exists = otherNames.any { it.trim().equals(nama.trim(), ignoreCase = true) }
        return if (exists) "Category already exists" else null
    }

    // Warna pakaian: wajib, hanya huruf, contoh: "Navy", "Biru Muda"
    fun validateColor(warna: String): String? {
        val error = validateText(warna, "Color", COLOR_MAX)
        if (error != null) return error
        return if (!COLOR_REGEX.matches(warna.trim())) "Color can only contain letters" else null
    }

    // Ukuran pakaian: wajib, maksimal 10 karakter, contoh: "M", "XL", "30", "40"
    fun validateSize(ukuran: String): String? {
        val value = ukuran.trim()
        return when {
            value.isEmpty() -> "Size is required"
            value.length > SIZE_MAX -> "Size must be at most $SIZE_MAX characters"
            !SIZE_REGEX.matches(value) -> "Size can only contain letters and numbers"
            else -> null
        }
    }

    // Harga wishlist: wajib, angka bulat, lebih dari 0, maksimal Rp 100.000.000
    fun validatePrice(harga: String): String? {
        val text = harga.trim()
        val value = text.toLongOrNull()
        return when {
            text.isEmpty() -> "Price is required"
            text.any { !it.isDigit() } || value == null -> "Price must be a whole number"
            value <= 0L -> "Price must be greater than 0"
            value > PRICE_MAX -> "Price cannot exceed ${Formatters.rupiah(PRICE_MAX.toDouble())}"
            else -> null
        }
    }

    // Tanggal jadwal: wajib, mulai hari ini (besok dan seterusnya juga boleh),
    // tidak boleh tanggal yang sudah lewat, dan paling jauh 31 Desember tahun depan.
    // originalDate diisi saat mengubah jadwal lama, supaya tanggal lamanya tetap boleh disimpan.
    fun validateScheduleDate(tanggal: String, originalDate: String? = null): String? = when {
        tanggal.isBlank() -> "Date is required"
        tanggal == originalDate -> null
        tanggal < Formatters.today() -> "Date cannot be in the past"
        tanggal > Formatters.maxScheduleDate() ->
            "Date can be at most ${Formatters.displayDate(Formatters.maxScheduleDate())}"
        else -> null
    }
}