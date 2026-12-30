package com.example.a0178_wardrobee.util

import android.util.Patterns

// Pengecekan isi form sebelum data dikirim ke server.
// Setiap fungsi mengembalikan pesan error, atau null kalau isinya sudah benar.
object Validation {

    fun validateName(nama: String): String? =
        if (nama.isBlank()) "Name is required" else null

    fun validateEmail(email: String): String? = when {
        email.isBlank() -> "Email is required"
        !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Invalid email format"
        else -> null
    }

    // Untuk Register: password minimal 6 karakter (batas bawaan Supabase)
    fun validatePassword(password: String): String? = when {
        password.isBlank() -> "Password is required"
        password.length < 6 -> "Password must be at least 6 characters"
        else -> null
    }

    // Untuk kolom wajib lain, contoh: validateRequired(warna, "Color")
    fun validateRequired(value: String, fieldName: String): String? =
        if (value.isBlank()) "$fieldName is required" else null

    // Untuk harga wishlist: wajib, berupa angka, dan tidak boleh negatif
    fun validatePrice(harga: String): String? {
        val value = harga.trim().toDoubleOrNull()
        return when {
            harga.isBlank() -> "Price is required"
            value == null -> "Price must be a number"
            value < 0 -> "Price cannot be negative"
            else -> null
        }
    }
}