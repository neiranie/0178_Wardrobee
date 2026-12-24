package com.example.a0178_wardrobee.util

import android.util.Patterns

// Pengecekan isi form sebelum data dikirim ke server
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

    // Untuk Login: cukup dicek tidak kosong
    fun validateRequired(value: String, fieldName: String): String? =
        if (value.isBlank()) "$fieldName is required" else null
}