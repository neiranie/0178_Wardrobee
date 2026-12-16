package com.example.a0178_wardrobee.data.remote

import com.example.a0178_wardrobee.BuildConfig
import com.example.a0178_wardrobee.data.local.TokenManager
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Menyatukan Retrofit, OkHttp, interceptor, dan authenticator
class ApiClient(tokenManager: TokenManager) {

    private val baseUrl = BuildConfig.SUPABASE_URL + "/"
    private val apiKey = BuildConfig.SUPABASE_KEY

    // Klien khusus untuk meminta token baru (tanpa authenticator, supaya tidak berulang)
    private val refreshClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("apikey", apiKey)
                    .build()
            )
        }
        .build()

    private val refreshApi: AuthApi = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(refreshClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AuthApi::class.java)

    // Klien utama aplikasi
    private val client = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager, apiKey))
        .authenticator(TokenAuthenticator(tokenManager, refreshApi))
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApi: AuthApi = retrofit.create(AuthApi::class.java)
    val wardrobeApi: WardrobeApi = retrofit.create(WardrobeApi::class.java)
}