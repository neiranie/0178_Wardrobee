package com.example.a0178_wardrobee.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.repository.AuthRepository
import com.example.a0178_wardrobee.util.Validation
import kotlinx.coroutines.launch

// Isi form Login dan statusnya
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

// Logika halaman Login
class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    // Isi form Login saat ini, diubah lewat fungsi di bawah
    var uiState by mutableStateOf(LoginUiState())
        private set

    // Dipanggil setiap kali kolom email diketik, error ikut dihapus
    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, emailError = null, errorMessage = null)
    }

    // Dipanggil setiap kali kolom password diketik, error ikut dihapus
    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, passwordError = null, errorMessage = null)
    }

    // Cek form, lalu kirim Login ke server
    fun login() {
        // Cegah klik berulang saat proses login masih berjalan
        if (uiState.isLoading) return

        val emailError = Validation.validateEmail(uiState.email)
        val passwordError = Validation.validateLoginPassword(uiState.password)

        if (emailError != null || passwordError != null) {
            uiState = uiState.copy(emailError = emailError, passwordError = passwordError)
            return
        }

        // viewModelScope: proses berjalan di latar belakang dan otomatis berhenti jika halaman ditutup
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = authRepository.login(uiState.email.trim(), uiState.password)
            uiState = if (result.isSuccess) {
                uiState.copy(isLoading = false, isSuccess = true)
            } else {
                uiState.copy(isLoading = false, errorMessage = result.exceptionOrNull()?.message)
            }
        }
    }
}