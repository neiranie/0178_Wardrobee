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

// Logika daftar outfit: lihat dan hapus
class OutfitViewModel(private val repository: OutfitRepository) : ViewModel() {

    var uiState by mutableStateOf(ListUiState<Outfit>())
        private set

    var message by mutableStateOf<String?>(null)
        private set

    fun loadOutfits() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getOutfits()
                .onSuccess { uiState = ListUiState(items = it, isLoading = false) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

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

    fun clearMessage() {
        message = null
    }
}