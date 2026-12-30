package com.example.a0178_wardrobee.ui.outfit

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.model.Clothes
import com.example.a0178_wardrobee.data.model.Outfit
import com.example.a0178_wardrobee.data.repository.ClothesRepository
import com.example.a0178_wardrobee.data.repository.OutfitRepository
import com.example.a0178_wardrobee.util.Validation
import kotlinx.coroutines.launch

// Isi form outfit dan statusnya
data class OutfitFormState(
    val nama: String = "",
    val tema: String? = null,
    val catatan: String = "",
    val selectedClothesIds: Set<Long> = emptySet(),
    val allClothes: List<Clothes> = emptyList(),
    val namaError: String? = null,
    val temaError: String? = null,
    val clothesError: String? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

// Logika form tambah dan ubah outfit, termasuk memilih pakaian
class OutfitFormViewModel(
    private val outfitRepository: OutfitRepository,
    private val clothesRepository: ClothesRepository
) : ViewModel() {

    var state by mutableStateOf(OutfitFormState())
        private set

    private var editId: Long? = null
    private var loaded = false

    fun load(id: Long?) {
        if (loaded) return
        loaded = true
        editId = id

        viewModelScope.launch {
            // Semua pakaian untuk dipilih
            val clothes = clothesRepository.getClothes().getOrElse {
                state = state.copy(isLoading = false, errorMessage = it.message)
                return@launch
            }
            var newState = state.copy(allClothes = clothes)

            // Kalau mode ubah, isi form dengan data outfit lama
            if (id != null) {
                outfitRepository.getOutfitById(id)
                    .onSuccess { outfit ->
                        newState = newState.copy(
                            nama = outfit.nama,
                            tema = outfit.tema,
                            catatan = outfit.catatan.orEmpty(),
                            selectedClothesIds = outfit.outfitItems.orEmpty().map { it.clothesId }.toSet()
                        )
                    }
                    .onFailure { newState = newState.copy(errorMessage = it.message) }
            }
            state = newState.copy(isLoading = false)
        }
    }

    fun onNamaChange(value: String) {
        state = state.copy(nama = value, namaError = null)
    }

    fun onTemaChange(value: String) {
        state = state.copy(tema = value, temaError = null)
    }

    fun onCatatanChange(value: String) {
        state = state.copy(catatan = value)
    }

    // Centang atau hapus centang satu pakaian
    fun toggleClothes(id: Long) {
        val selected = state.selectedClothesIds
        state = state.copy(
            selectedClothesIds = if (id in selected) selected - id else selected + id,
            clothesError = null
        )
    }

    fun save() {
        val namaError = Validation.validateRequired(state.nama, "Name")
        val temaError = if (state.tema == null) "Theme is required" else null
        val clothesError = if (state.selectedClothesIds.isEmpty()) "Select at least one clothes" else null

        if (namaError != null || temaError != null || clothesError != null) {
            state = state.copy(namaError = namaError, temaError = temaError, clothesError = clothesError)
            return
        }

        val tema = state.tema ?: return
        val outfit = Outfit(
            nama = state.nama.trim(),
            tema = tema,
            catatan = state.catatan.trim().ifBlank { null }
        )
        val clothesIds = state.selectedClothesIds.toList()

        viewModelScope.launch {
            state = state.copy(isSaving = true, errorMessage = null)
            val id = editId
            val result = if (id == null) {
                outfitRepository.addOutfit(outfit, clothesIds)
            } else {
                outfitRepository.updateOutfit(id, outfit, clothesIds)
            }
            state = if (result.isSuccess) {
                state.copy(isSaving = false, isSaved = true)
            } else {
                state.copy(isSaving = false, errorMessage = result.exceptionOrNull()?.message)
            }
        }
    }
}