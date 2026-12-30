package com.example.a0178_wardrobee.data.model

import com.google.gson.annotations.SerializedName

// Tabel profiles (User)
data class Profile(
    val id: String,
    val nama: String,
    val email: String,
    val role: String,
    @SerializedName("created_at") val createdAt: String? = null
) {
    // true kalau role pengguna adalah Admin
    val isAdmin: Boolean
        get() = role == "admin"
}