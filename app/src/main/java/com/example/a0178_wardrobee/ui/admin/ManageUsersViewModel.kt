package com.example.a0178_wardrobee.ui.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.model.Profile
import com.example.a0178_wardrobee.data.repository.AuthRepository
import com.example.a0178_wardrobee.data.repository.UserRepository
import com.example.a0178_wardrobee.ui.components.ListUiState
import kotlinx.coroutines.launch

// Logika Manage Users (khusus Admin): lihat, cari (nama atau email), dan ubah role pengguna
class ManageUsersViewModel(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    // Status daftar (isi data, loading, error). private set: hanya bisa diubah dari ViewModel ini
    var uiState by mutableStateOf(ListUiState<Profile>())
        private set

    // ID Admin yang sedang login, supaya role akun sendiri tidak bisa diubah
    var currentUserId by mutableStateOf<String?>(null)
        private set

    // Kata kunci pencarian yang diketik Admin
    var searchQuery by mutableStateOf("")
        private set

    // Daftar yang ditampilkan: pengguna yang nama atau emailnya mengandung kata kunci
    val filteredItems: List<Profile>
        get() {
            val keyword = searchQuery.trim()
            if (keyword.isEmpty()) return uiState.items
            return uiState.items.filter {
                it.nama.contains(keyword, ignoreCase = true) ||
                        it.email.contains(keyword, ignoreCase = true)
            }
        }

    // Pesan singkat untuk ditampilkan sebagai Toast
    var message by mutableStateOf<String?>(null)
        private set

    // Mengambil semua pengguna dari server
    fun loadUsers() {
        viewModelScope.launch {
            currentUserId = authRepository.getUserId()
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            userRepository.getAllUsers()
                .onSuccess { uiState = ListUiState(items = it, isLoading = false) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    // Menyimpan kata kunci baru, daftar langsung tersaring
    fun onSearchChange(value: String) {
        searchQuery = value.take(50)
    }

    // Ubah User menjadi Admin, atau Admin menjadi User
    fun toggleRole(profile: Profile) {
        if (profile.id == currentUserId) {
            message = "You cannot change your own role"
            return
        }
        val newRole = if (profile.isAdmin) "user" else "admin"

        viewModelScope.launch {
            userRepository.updateRole(profile.id, newRole)
                .onSuccess {
                    message = "Role updated"
                    loadUsers()
                }
                .onFailure { message = it.message }
        }
    }

    // Menghapus pesan setelah Toast ditampilkan, supaya tidak muncul lagi
    fun clearMessage() {
        message = null
    }
}