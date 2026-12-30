package com.example.a0178_wardrobee.ui.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.model.Profile
import com.example.a0178_wardrobee.data.repository.AuthRepository
import kotlinx.coroutines.launch

// Data yang tampil di halaman Profile
data class ProfileUiState(
    val profile: Profile? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

// Logika Profile: menampilkan data akun dan Logout
class ProfileViewModel(private val authRepository: AuthRepository) : ViewModel() {

    // Data Profile saat ini
    var uiState by mutableStateOf(ProfileUiState())
        private set

    // Mengambil profil akun yang sedang login
    fun loadProfile() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            // fold: pilih hasil sesuai berhasil (onSuccess) atau gagal (onFailure)
            uiState = authRepository.getMyProfile().fold(
                onSuccess = { ProfileUiState(profile = it, isLoading = false) },
                onFailure = { ProfileUiState(isLoading = false, errorMessage = it.message) }
            )
        }
    }

    // Setelah sesi dihapus, navigasi otomatis kembali ke Login (REQ-AUTH-10)
    fun logout() {
        viewModelScope.launch { authRepository.logout() }
    }
}