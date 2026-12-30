package com.example.a0178_wardrobee.data.model

import com.google.gson.annotations.SerializedName

// Dikirim saat Login (REQ-AUTH-04)
data class LoginRequest(
    val email: String,
    val password: String
)

// Dikirim saat Register (REQ-AUTH-01)
// "nama" disimpan di data tambahan akun, lalu disalin ke tabel profiles oleh trigger
data class RegisterRequest(
    val email: String,
    val password: String,
    val data: RegisterData
)

// Data tambahan saat Register, berisi nama pengguna
data class RegisterData(
    val nama: String
)

// Dikirim saat meminta Access Token baru (REQ-AUTH-08)
data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

// Balasan server setelah Login, Register, atau refresh token (REQ-AUTH-05)
data class AuthResponse(
    @SerializedName("access_token") val accessToken: String? = null,
    @SerializedName("refresh_token") val refreshToken: String? = null,
    val user: AuthUser? = null
)

// Data akun yang dikirim balik server, id-nya dipakai sebagai id pengguna
data class AuthUser(
    val id: String,
    val email: String? = null
)