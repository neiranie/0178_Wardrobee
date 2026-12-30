package com.example.a0178_wardrobee.ui.outfit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.model.Outfit
import com.example.a0178_wardrobee.data.repository.OutfitRepository
import com.example.a0178_wardrobee.ui.components.ListUiState
import kotlinx.coroutines.launch

// Logika daftar outfit: lihat, cari berdasarkan nama, filter tema, dan hapus
class OutfitViewModel(private val repository: OutfitRepository) : ViewModel() {

    // Status daftar (isi data, loading, error). private set: hanya bisa diubah dari ViewModel ini
    var uiState by mutableStateOf(ListUiState<Outfit>())
        private set

    // Kata kunci pencarian yang diketik pengguna
    var searchQuery by mutableStateOf("")
        private set

    // Tema yang dipilih di filter. null = semua tema (All)
    var themeFilter by mutableStateOf<String?>(null)
        private set

    // Daftar yang ditampilkan: cocok dengan kata kunci nama DAN tema yang dipilih
    val filteredItems: List<Outfit>
        get() {
            val keyword = searchQuery.trim()
            return uiState.items.filter { outfit ->
                (keyword.isEmpty() || outfit.nama.contains(keyword, ignoreCase = true)) &&
                        (themeFilter == null || outfit.tema == themeFilter)
            }
        }

    // Pesan singkat untuk ditampilkan sebagai Toast
    var message by mutableStateOf<String?>(null)
        private set

    // Mengambil semua outfit dari server
    fun loadOutfits() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getOutfits()
                .onSuccess { uiState = ListUiState(items = it, isLoading = false) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    // Menyimpan kata kunci baru, daftar langsung tersaring
    fun onSearchChange(value: String) {
        searchQuery = value.take(50)
    }

    // Mengganti tema filter (null = All)
    fun onThemeFilterChange(theme: String?) {
        themeFilter = theme
    }

    // Menghapus outfit, lalu memuat ulang daftar
    fun deleteOutfit(id: Long) {
        viewModelScope.launch {
            repository.deleteOutfit(id)
                .onSuccess {
                    message = "Outfit deleted"
                    loadOutfits()
                }
                .onFailure { message = it.message }
        }
    }

    // Menghapus pesan setelah Toast ditampilkan, supaya tidak muncul lagi
    fun clearMessage() {
        message = null
    }
}