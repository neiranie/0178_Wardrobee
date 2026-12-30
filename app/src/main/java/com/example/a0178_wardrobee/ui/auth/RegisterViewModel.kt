package com.example.a0178_wardrobee.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.repository.AuthRepository
import com.example.a0178_wardrobee.util.Validation
import kotlinx.coroutines.launch

// Isi form Register dan statusnya
data class RegisterUiState(
    val nama: String = "",
    val email: String = "",
    val password: String = "",
    val namaError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var uiState by mutableStateOf(RegisterUiState())
        private set

    fun onNamaChange(value: String) {
        uiState = uiState.copy(nama = value, namaError = null, errorMessage = null)
    }

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, emailError = null, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, passwordError = null, errorMessage = null)
    }

    // Cek form, lalu daftarkan akun baru (role otomatis User)
    fun register() {
        val namaError = Validation.validateName(uiState.nama)
        val emailError = Validation.validateEmail(uiState.email)
        val passwordError = Validation.validatePassword(uiState.password)

        if (namaError != null || emailError != null || passwordError != null) {
            uiState = uiState.copy(
                namaError = namaError,
                emailError = emailError,
                passwordError = passwordError
            )
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = authRepository.register(
                uiState.nama.trim(),
                uiState.email.trim(),
                uiState.password
            )
            uiState = if (result.isSuccess) {
                uiState.copy(isLoading = false, isSuccess = true)
            } else {
                uiState.copy(isLoading = false, errorMessage = result.exceptionOrNull()?.message)
            }
        }
    }
}