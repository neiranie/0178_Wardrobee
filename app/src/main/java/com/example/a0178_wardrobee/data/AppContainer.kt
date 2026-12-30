package com.example.a0178_wardrobee.data

import android.content.Context
import com.example.a0178_wardrobee.data.local.ScheduleFileManager
import com.example.a0178_wardrobee.data.local.TokenManager
import com.example.a0178_wardrobee.data.remote.ApiClient
import com.example.a0178_wardrobee.data.repository.AuthRepository
import com.example.a0178_wardrobee.data.repository.CategoryRepository
import com.example.a0178_wardrobee.data.repository.ClothesRepository
import com.example.a0178_wardrobee.data.repository.OutfitRepository
import com.example.a0178_wardrobee.data.repository.ScheduleRepository
import com.example.a0178_wardrobee.data.repository.UserRepository
import com.example.a0178_wardrobee.data.repository.WishlistRepository

// Membuat objek yang dipakai bersama oleh semua layar (cukup dibuat sekali)
class AppContainer(context: Context) {
    val tokenManager = TokenManager(context)
    private val apiClient = ApiClient(tokenManager)
    private val api = apiClient.wardrobeApi

    val authRepository = AuthRepository(apiClient.authApi, api, tokenManager)
    val categoryRepository = CategoryRepository(api)
    val clothesRepository = ClothesRepository(api)
    val outfitRepository = OutfitRepository(api)
    val scheduleRepository = ScheduleRepository(api)
    val wishlistRepository = WishlistRepository(api)
    val userRepository = UserRepository(api)

    // Penyimpanan jadwal ke file lokal
    val scheduleFileManager = ScheduleFileManager(context)
}