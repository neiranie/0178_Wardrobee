package com.example.a0178_wardrobee.data.remote

import com.example.a0178_wardrobee.data.model.AuthResponse
import com.example.a0178_wardrobee.data.model.LoginRequest
import com.example.a0178_wardrobee.data.model.RefreshRequest
import com.example.a0178_wardrobee.data.model.RegisterRequest
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// Endpoint Auth Supabase (SRS 4.4)
interface AuthApi {

    // Daftar akun baru
    @POST("auth/v1/signup")
    suspend fun register(@Body body: RegisterRequest): Response<AuthResponse>

    // Login dengan email dan password
    @POST("auth/v1/token?grant_type=password")
    suspend fun login(@Body body: LoginRequest): Response<AuthResponse>

    // Meminta Access Token baru memakai Refresh Token
    // Bukan suspend, karena dipanggil dari TokenAuthenticator
    @POST("auth/v1/token?grant_type=refresh_token")
    fun refreshToken(@Body body: RefreshRequest): Call<AuthResponse>

    // Logout: membatalkan Refresh Token di server
    @POST("auth/v1/logout")
    suspend fun logout(): Response<Unit>
}