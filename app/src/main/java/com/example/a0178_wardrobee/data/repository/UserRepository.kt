package com.example.a0178_wardrobee.data.repository

import com.example.a0178_wardrobee.data.model.Profile
import com.example.a0178_wardrobee.data.remote.WardrobeApi

// Manage Users (khusus Admin): melihat semua pengguna dan mengubah role.
// Aturan akses di database memastikan hanya Admin yang bisa melihat semua profil
// dan mengubah role, dan Admin tidak bisa mengubah role akunnya sendiri.
class UserRepository(private val api: WardrobeApi) {

    // Mengambil semua pengguna, diurutkan dari yang paling lama terdaftar
    suspend fun getAllUsers(): Result<List<Profile>> =
        apiCall("Failed to load users") { api.getAllProfiles() }

    // role: "user" atau "admin"
    suspend fun updateRole(userId: String, role: String): Result<Unit> =
        apiCall("Failed to update role") { api.updateRole("eq.$userId", mapOf("role" to role)) }
}