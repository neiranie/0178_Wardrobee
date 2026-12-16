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

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenManager.getAccessToken() }

        val builder = chain.request().newBuilder()
            .header("apikey", apiKey)

        if (!token.isNullOrBlank()) {
            builder.header("Authorization", "Bearer $token")
        }

        return chain.proceed(builder.build())
    }
}