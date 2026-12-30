package com.example.a0178_wardrobee.ui.category

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.model.Category
import com.example.a0178_wardrobee.data.repository.CategoryRepository
import com.example.a0178_wardrobee.ui.components.ListUiState
import com.example.a0178_wardrobee.util.Validation
import kotlinx.coroutines.launch

// Logika CRUD Kategori: lihat, tambah, ubah, hapus
class CategoryViewModel(private val repository: CategoryRepository) : ViewModel() {

    var uiState by mutableStateOf(ListUiState<Category>())
        private set

    // Pesan singkat untuk ditampilkan sebagai Toast
    var message by mutableStateOf<String?>(null)
        private set

    fun loadCategories() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getCategories()
                .onSuccess { uiState = ListUiState(items = it, isLoading = false) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    // id null = tambah kategori baru, id terisi = ubah kategori
    fun saveCategory(id: Long?, nama: String, onSuccess: () -> Unit) {
        val error = Validation.validateRequired(nama, "Category name")
        if (error != null) {
            message = error
            return
        }

        viewModelScope.launch {
            val result = if (id == null) {
                repository.addCategory(nama.trim())
            } else {
                repository.updateCategory(id, nama.trim())
            }
            result
                .onSuccess {
                    message = if (id == null) "Category added" else "Category updated"
                    onSuccess()
                    loadCategories()
                }
                .onFailure { message = it.message }
        }
    }

    fun deleteCategory(id: Long) {
        viewModelScope.launch {
            repository.deleteCategory(id)
                .onSuccess {
                    message = "Category deleted"
                    loadCategories()
                }
                .onFailure { message = it.message }
        }
    }

    fun clearMessage() {
        message = null
    }
}