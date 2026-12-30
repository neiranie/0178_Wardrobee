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

// Logika CRUDS Kategori: lihat, tambah, ubah, hapus, dan cari berdasarkan nama
class CategoryViewModel(private val repository: CategoryRepository) : ViewModel() {

    // Status daftar (isi data, loading, error). private set: hanya bisa diubah dari ViewModel ini
    var uiState by mutableStateOf(ListUiState<Category>())
        private set

    // Kata kunci pencarian yang diketik pengguna
    var searchQuery by mutableStateOf("")
        private set

    // Daftar yang ditampilkan: kategori yang namanya mengandung kata kunci (huruf besar/kecil tidak dibedakan)
    val filteredItems: List<Category>
        get() {
            val keyword = searchQuery.trim()
            if (keyword.isEmpty()) return uiState.items
            return uiState.items.filter { it.nama.contains(keyword, ignoreCase = true) }
        }

    // Pesan singkat untuk ditampilkan sebagai Toast
    var message by mutableStateOf<String?>(null)
        private set

    // true saat data dialog sedang dikirim ke server (tombol Save menampilkan loading)
    var isSaving by mutableStateOf(false)
        private set

    // Pesan error di dalam dialog form, contoh: "Category already exists"
    var formError by mutableStateOf<String?>(null)
        private set

    // Mengambil semua kategori dari server
    fun loadCategories() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getCategories()
                .onSuccess { uiState = ListUiState(items = it, isLoading = false) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    // Menyimpan kata kunci baru, daftar langsung tersaring
    fun onSearchChange(value: String) {
        searchQuery = value.take(50)
    }

    // Nama kategori lain (selain yang sedang diubah), dipakai untuk cek nama kembar
    fun otherNames(editId: Long?): List<String> =
        uiState.items.filter { it.id != editId }.map { it.nama }

    // id null = tambah kategori baru, id terisi = ubah kategori
    fun saveCategory(id: Long?, nama: String, onSuccess: () -> Unit) {
        if (isSaving) return

        val error = Validation.validateCategoryName(nama, otherNames(id))
        if (error != null) {
            formError = error
            return
        }

        viewModelScope.launch {
            isSaving = true
            formError = null
            val result = if (id == null) {
                repository.addCategory(nama.trim())
            } else {
                repository.updateCategory(id, nama.trim())
            }
            isSaving = false
            result
                .onSuccess {
                    message = if (id == null) "Category added" else "Category updated"
                    onSuccess()
                    loadCategories()
                }
                .onFailure { formError = it.message }
        }
    }

    // Menghapus kategori, lalu memuat ulang daftar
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

    // Menghapus pesan error dialog (saat dialog dibuka atau kolom diketik)
    fun clearFormError() {
        formError = null
    }

    // Menghapus pesan setelah Toast ditampilkan, supaya tidak muncul lagi
    fun clearMessage() {
        message = null
    }
}