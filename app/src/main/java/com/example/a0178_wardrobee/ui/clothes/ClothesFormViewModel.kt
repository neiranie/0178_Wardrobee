package com.example.a0178_wardrobee.ui.clothes

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.model.Category
import com.example.a0178_wardrobee.data.model.Clothes
import com.example.a0178_wardrobee.data.repository.CategoryRepository
import com.example.a0178_wardrobee.data.repository.ClothesRepository
import com.example.a0178_wardrobee.util.Validation
import kotlinx.coroutines.launch

// Isi form pakaian dan statusnya
data class ClothesFormState(
    val nama: String = "",
    val warna: String = "",
    val ukuran: String = "",
    val categoryId: Long? = null,
    val categories: List<Category> = emptyList(),
    val namaError: String? = null,
    val warnaError: String? = null,
    val ukuranError: String? = null,
    val categoryError: String? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

// Logika form tambah dan ubah pakaian
class ClothesFormViewModel(
    private val clothesRepository: ClothesRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    // Isi form saat ini
    var state by mutableStateOf(ClothesFormState())
        private set

    // id pakaian yang sedang diubah (null jika tambah baru)
    private var editId: Long? = null
    // Penanda supaya data tidak diambil ulang saat layar diputar
    private var loaded = false

    // id null = tambah pakaian, id terisi = ambil data pakaian untuk diubah
    fun load(id: Long?) {
        if (loaded) return
        loaded = true
        editId = id

        viewModelScope.launch {
            // Pilihan kategori wajib ada sebelum pakaian bisa disimpan
            val categories = categoryRepository.getCategories().getOrElse {
                state = state.copy(isLoading = false, errorMessage = it.message)
                return@launch
            }
            var newState = state.copy(categories = categories)

            if (id != null) {
                clothesRepository.getClothesById(id)
                    .onSuccess { clothes ->
                        newState = newState.copy(
                            nama = clothes.nama,
                            warna = clothes.warna,
                            ukuran = clothes.ukuran,
                            categoryId = clothes.categoryId
                        )
                    }
                    .onFailure { newState = newState.copy(errorMessage = it.message) }
            }
            state = newState.copy(isLoading = false)
        }
    }

    // Dipanggil saat kolom nama diketik
    fun onNamaChange(value: String) {
        state = state.copy(nama = value, namaError = null, errorMessage = null)
    }

    // Dipanggil saat kolom warna diketik
    fun onWarnaChange(value: String) {
        state = state.copy(warna = value, warnaError = null)
    }

    // Dipanggil saat kolom ukuran diketik. Huruf otomatis dijadikan kapital, contoh: m -> M
    fun onUkuranChange(value: String) {
        state = state.copy(ukuran = value.uppercase(), ukuranError = null)
    }

    // Dipanggil saat kategori dipilih dari dropdown
    fun onCategoryChange(category: Category) {
        state = state.copy(categoryId = category.id, categoryError = null)
    }

    // Cek form, lalu tambah atau ubah pakaian sesuai mode
    fun save() {
        // Cegah klik berulang saat data masih dikirim
        if (state.isSaving) return

        val namaError = Validation.validateText(state.nama, "Name", Validation.NAME_MAX)
        val warnaError = Validation.validateColor(state.warna)
        val ukuranError = Validation.validateSize(state.ukuran)
        val categoryError = if (state.categoryId == null) "Category is required" else null

        if (namaError != null || warnaError != null || ukuranError != null || categoryError != null) {
            state = state.copy(
                namaError = namaError,
                warnaError = warnaError,
                ukuranError = ukuranError,
                categoryError = categoryError
            )
            return
        }

        val categoryId = state.categoryId ?: return
        val clothes = Clothes(
            categoryId = categoryId,
            nama = state.nama.trim(),
            warna = state.warna.trim(),
            ukuran = state.ukuran.trim()
        )

        viewModelScope.launch {
            state = state.copy(isSaving = true, errorMessage = null)
            val id = editId
            val result = if (id == null) {
                clothesRepository.addClothes(clothes)
            } else {
                clothesRepository.updateClothes(id, clothes)
            }
            state = if (result.isSuccess) {
                state.copy(isSaving = false, isSaved = true)
            } else {
                state.copy(isSaving = false, errorMessage = result.exceptionOrNull()?.message)
            }
        }
    }
}