package com.example.a0178_wardrobee.ui.clothes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.model.Clothes
import com.example.a0178_wardrobee.data.repository.ClothesRepository
import com.example.a0178_wardrobee.ui.components.ListUiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Logika daftar pakaian: lihat, cari berdasarkan nama, dan hapus
class ClothesViewModel(private val repository: ClothesRepository) : ViewModel() {

    // Status daftar (isi data, loading, error). private set: hanya bisa diubah dari ViewModel ini
    var uiState by mutableStateOf(ListUiState<Clothes>())
        private set

    // Kata kunci pencarian yang diketik pengguna
    var searchQuery by mutableStateOf("")
        private set

    // Pesan singkat untuk ditampilkan sebagai Toast
    var message by mutableStateOf<String?>(null)
        private set

    // Proses pencarian yang sedang menunggu, dibatalkan jika pengguna mengetik lagi
    private var searchJob: Job? = null

    // Mengambil daftar pakaian sesuai kata kunci pencarian
    fun loadClothes() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getClothes(searchQuery)
                .onSuccess { uiState = ListUiState(items = it, isLoading = false) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    // Pencarian dijalankan 0,4 detik setelah pengguna berhenti mengetik
    fun onSearchChange(value: String) {
        searchQuery = value
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(400)
            loadClothes()
        }
    }

    // Menghapus pakaian, lalu memuat ulang daftar
    fun deleteClothes(id: Long) {
        viewModelScope.launch {
            repository.deleteClothes(id)
                .onSuccess {
                    message = "Clothes deleted"
                    loadClothes()
                }
                .onFailure { message = it.message }
        }
    }

    // Menghapus pesan setelah Toast ditampilkan, supaya tidak muncul lagi
    fun clearMessage() {
        message = null
    }
}