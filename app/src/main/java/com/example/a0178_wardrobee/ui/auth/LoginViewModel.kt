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

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, emailError = null, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, passwordError = null, errorMessage = null)
    }

    // Cek form, lalu kirim Login ke server
    fun login() {
        val emailError = Validation.validateEmail(uiState.email)
        val passwordError = Validation.validateRequired(uiState.password, "Password")

        if (emailError != null || passwordError != null) {
            uiState = uiState.copy(emailError = emailError, passwordError = passwordError)
            return
        }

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