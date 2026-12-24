package com.example.a0178_wardrobee.data

import android.content.Context
import com.example.a0178_wardrobee.data.local.TokenManager
import com.example.a0178_wardrobee.data.remote.ApiClient
import com.example.a0178_wardrobee.data.repository.AuthRepository

// Membuat objek yang dipakai bersama oleh semua layar
class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    private val apiClient = ApiClient(tokenManager)

    val authRepository = AuthRepository(apiClient.authApi, apiClient.wardrobeApi, tokenManager)
}