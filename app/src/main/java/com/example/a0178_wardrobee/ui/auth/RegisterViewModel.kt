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

// Logika halaman Register
class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    // Isi form Register saat ini, diubah lewat fungsi di bawah
    var uiState by mutableStateOf(RegisterUiState())
        private set

    // Dipanggil setiap kali kolom nama diketik, error ikut dihapus
    fun onNamaChange(value: String) {
        uiState = uiState.copy(nama = value, namaError = null, errorMessage = null)
    }

    // Dipanggil setiap kali kolom email diketik, error ikut dihapus
    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, emailError = null, errorMessage = null)
    }

    // Dipanggil setiap kali kolom password diketik, error ikut dihapus
    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, passwordError = null, errorMessage = null)
    }

    // Cek form (nama, email, password), lalu daftarkan akun baru (role otomatis User)
    fun register() {
        // Cegah klik berulang saat proses register masih berjalan
        if (uiState.isLoading) return

        val namaError = Validation.validatePersonName(uiState.nama)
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