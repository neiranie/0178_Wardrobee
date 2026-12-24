package com.example.a0178_wardrobee.data.repository

import com.example.a0178_wardrobee.data.local.TokenManager
import com.example.a0178_wardrobee.data.model.LoginRequest
import com.example.a0178_wardrobee.data.model.Profile
import com.example.a0178_wardrobee.data.model.RegisterData
import com.example.a0178_wardrobee.data.model.RegisterRequest
import com.example.a0178_wardrobee.data.remote.AuthApi
import com.example.a0178_wardrobee.data.remote.WardrobeApi
import kotlinx.coroutines.flow.Flow
import java.io.IOException

// Mengatur Register, Login, Logout, dan pengambilan profil
class AuthRepository(
    private val authApi: AuthApi,
    private val wardrobeApi: WardrobeApi,
    private val tokenManager: TokenManager
) {

    val isLoggedIn: Flow<Boolean> = tokenManager.isLoggedIn

    // REQ-AUTH-01: daftar akun baru dengan role User
    suspend fun register(nama: String, email: String, password: String): Result<Unit> {
        return try {
            val response = authApi.register(
                RegisterRequest(email, password, RegisterData(nama))
            )
            if (response.isSuccessful) {
                Result.success(Unit)
            } else {
                val error = response.errorBody()?.string().orEmpty()
                val message = when {
                    error.contains("already", ignoreCase = true) -> "Email is already registered"
                    error.contains("password", ignoreCase = true) -> "Password must be at least 6 characters"
                    else -> "Registration failed. Please try again"
                }
                Result.failure(Exception(message))
            }
        } catch (e: IOException) {
            Result.failure(Exception("No internet connection"))
        } catch (e: Exception) {
            Result.failure(Exception("Registration failed. Please try again"))
        }
    }

    // REQ-AUTH-04 dan REQ-AUTH-05: login lalu simpan token
    suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            val response = authApi.login(LoginRequest(email, password))
            val body = response.body()
            val accessToken = body?.accessToken
            val refreshToken = body?.refreshToken
            val userId = body?.user?.id

            if (response.isSuccessful && accessToken != null && refreshToken != null && userId != null) {
                tokenManager.saveSession(accessToken, refreshToken, userId)
                Result.success(Unit)
            } else if (response.code() == 400) {
                Result.failure(Exception("Incorrect email or password"))
            } else {
                Result.failure(Exception("Login failed. Please try again"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("No internet connection"))
        } catch (e: Exception) {
            Result.failure(Exception("Login failed. Please try again"))
        }
    }

    // REQ-AUTH-10: logout dan hapus token dari HP
    suspend fun logout() {
        try {
            authApi.logout()
        } catch (e: Exception) {
            // Tetap hapus sesi walaupun server tidak bisa dihubungi
        }
        tokenManager.clearSession()
    }

    // Mengambil profil pengguna yang sedang login (nama, email, role)
    suspend fun getMyProfile(): Result<Profile> {
        return try {
            val userId = tokenManager.getUserId()
                ?: return Result.failure(Exception("Session expired"))
            val response = wardrobeApi.getProfile("eq.$userId")
            val profile = response.body()?.firstOrNull()
            if (response.isSuccessful && profile != null) {
                Result.success(profile)
            } else {
                Result.failure(Exception("Failed to load profile"))
            }
        } catch (e: IOException) {
            Result.failure(Exception("No internet connection"))
        } catch (e: Exception) {
            Result.failure(Exception("Failed to load profile"))
        }
    }
}