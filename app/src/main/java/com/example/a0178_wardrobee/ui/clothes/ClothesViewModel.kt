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

    var uiState by mutableStateOf(ListUiState<Clothes>())
        private set

    // Kata kunci pencarian yang diketik pengguna
    var searchQuery by mutableStateOf("")
        private set

    var message by mutableStateOf<String?>(null)
        private set

    private var searchJob: Job? = null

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

    fun clearMessage() {
        message = null
    }
}