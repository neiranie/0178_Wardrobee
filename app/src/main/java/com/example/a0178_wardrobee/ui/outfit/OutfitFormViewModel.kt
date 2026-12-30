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
    val catatanError: String? = null,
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

    // Isi form saat ini
    var state by mutableStateOf(OutfitFormState())
        private set

    // id outfit yang sedang diubah (null jika tambah baru)
    private var editId: Long? = null
    // Penanda supaya data tidak diambil ulang saat layar diputar
    private var loaded = false

    // id null = tambah outfit, id terisi = ambil data outfit untuk diubah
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

    // Dipanggil saat kolom nama diketik
    fun onNamaChange(value: String) {
        state = state.copy(nama = value, namaError = null)
    }

    // Dipanggil saat tema dipilih
    fun onTemaChange(value: String) {
        state = state.copy(tema = value, temaError = null)
    }

    // Dipanggil saat kolom catatan diketik (catatan boleh kosong)
    fun onCatatanChange(value: String) {
        state = state.copy(catatan = value, catatanError = null)
    }

    // Centang atau hapus centang satu pakaian
    fun toggleClothes(id: Long) {
        val selected = state.selectedClothesIds
        state = state.copy(
            selectedClothesIds = if (id in selected) selected - id else selected + id,
            clothesError = null
        )
    }

    // Cek form, lalu tambah atau ubah outfit beserta pakaiannya
    fun save() {
        // Cegah klik berulang saat data masih dikirim
        if (state.isSaving) return

        val namaError = Validation.validateText(state.nama, "Outfit name", Validation.NAME_MAX)
        val temaError = if (state.tema == null) "Theme is required" else null
        val catatanError = Validation.validateOptional(state.catatan, "Notes", Validation.NOTES_MAX)
        val clothesError = if (state.selectedClothesIds.isEmpty()) "Select at least one clothes item" else null

        if (namaError != null || temaError != null || catatanError != null || clothesError != null) {
            state = state.copy(
                namaError = namaError,
                temaError = temaError,
                catatanError = catatanError,
                clothesError = clothesError
            )
            return
        }

        val tema = state.tema ?: return
        val outfit = Outfit(
            nama = state.nama.trim(),
            tema = tema,
            // Catatan kosong dikirim sebagai null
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