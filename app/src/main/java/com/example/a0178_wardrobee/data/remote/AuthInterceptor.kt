package com.example.a0178_wardrobee.data.remote

import com.example.a0178_wardrobee.data.local.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

// Menambahkan header apikey dan Authorization ke setiap permintaan (REQ-AUTH-07)
class AuthInterceptor(
    private val tokenManager: TokenManager,
    private val apiKey: String
) : Interceptor {

    // Dijalankan otomatis sebelum setiap permintaan dikirim ke server
    override fun intercept(chain: Interceptor.Chain): Response {
        // Ambil Access Token yang tersimpan
        val token = runBlocking { tokenManager.getAccessToken() }

        // apikey wajib ada di setiap permintaan ke Supabase
        val builder = chain.request().newBuilder()
            .header("apikey", apiKey)

        // Authorization hanya ditambahkan jika pengguna sudah login
        if (!token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        }

        // Lanjutkan permintaan dengan header yang sudah ditambahkan
        return chain.proceed(builder.build())
    }
}