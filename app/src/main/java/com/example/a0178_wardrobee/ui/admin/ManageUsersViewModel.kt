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

// Logika Manage Users (khusus Admin): lihat semua pengguna dan ubah role
class ManageUsersViewModel(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    var uiState by mutableStateOf(ListUiState<Profile>())
        private set

    // ID Admin yang sedang login, supaya role akun sendiri tidak bisa diubah
    var currentUserId by mutableStateOf<String?>(null)
        private set

    var message by mutableStateOf<String?>(null)
        private set

    fun loadUsers() {
        viewModelScope.launch {
            currentUserId = authRepository.getUserId()
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            userRepository.getAllUsers()
                .onSuccess { uiState = ListUiState(items = it, isLoading = false) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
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

    fun clearMessage() {
        message = null
    }
}