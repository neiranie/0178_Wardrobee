package com.example.a0178_wardrobee.ui.schedule

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.model.Outfit
import com.example.a0178_wardrobee.data.model.Schedule
import com.example.a0178_wardrobee.data.repository.OutfitRepository
import com.example.a0178_wardrobee.data.repository.ScheduleRepository
import com.example.a0178_wardrobee.util.Validation
import kotlinx.coroutines.launch

// Isi form jadwal dan statusnya
data class ScheduleFormState(
    val tanggal: String = "",          // format yyyy-MM-dd
    val acara: String = "",
    val outfitId: Long? = null,
    val catatan: String = "",
    val outfits: List<Outfit> = emptyList(),
    val tanggalError: String? = null,
    val acaraError: String? = null,
    val outfitError: String? = null,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false
)

// Logika form tambah dan ubah jadwal outfit
class ScheduleFormViewModel(
    private val scheduleRepository: ScheduleRepository,
    private val outfitRepository: OutfitRepository
) : ViewModel() {

    var state by mutableStateOf(ScheduleFormState())
        private set

    private var editId: Long? = null
    private var loaded = false

    fun load(id: Long?) {
        if (loaded) return
        loaded = true
        editId = id

        viewModelScope.launch {
            // Pilihan outfit untuk jadwal
            val outfits = outfitRepository.getOutfits().getOrElse {
                state = state.copy(isLoading = false, errorMessage = it.message)
                return@launch
            }
            var newState = state.copy(outfits = outfits)

            if (id != null) {
                scheduleRepository.getScheduleById(id)
                    .onSuccess { schedule ->
                        newState = newState.copy(
                            tanggal = schedule.tanggal,
                            acara = schedule.acara,
                            outfitId = schedule.outfitId,
                            catatan = schedule.catatan.orEmpty()
                        )
                    }
                    .onFailure { newState = newState.copy(errorMessage = it.message) }
            }
            state = newState.copy(isLoading = false)
        }
    }

    fun onTanggalChange(value: String) {
        state = state.copy(tanggal = value, tanggalError = null)
    }

    fun onAcaraChange(value: String) {
        state = state.copy(acara = value, acaraError = null)
    }

    fun onOutfitChange(outfit: Outfit) {
        state = state.copy(outfitId = outfit.id, outfitError = null)
    }

    fun onCatatanChange(value: String) {
        state = state.copy(catatan = value)
    }

    fun save() {
        val tanggalError = Validation.validateRequired(state.tanggal, "Date")
        val acaraError = Validation.validateRequired(state.acara, "Event")
        val outfitError = if (state.outfitId == null) "Outfit is required" else null

        if (tanggalError != null || acaraError != null || outfitError != null) {
            state = state.copy(tanggalError = tanggalError, acaraError = acaraError, outfitError = outfitError)
            return
        }

        val outfitId = state.outfitId ?: return
        val schedule = Schedule(
            outfitId = outfitId,
            tanggal = state.tanggal,
            acara = state.acara.trim(),
            catatan = state.catatan.trim().ifBlank { null }
        )

        viewModelScope.launch {
            state = state.copy(isSaving = true, errorMessage = null)
            val id = editId
            val result = if (id == null) {
                scheduleRepository.addSchedule(schedule)
            } else {
                scheduleRepository.updateSchedule(id, schedule)
            }
            state = if (result.isSuccess) {
                state.copy(isSaving = false, isSaved = true)
            } else {
                state.copy(isSaving = false, errorMessage = result.exceptionOrNull()?.message)
            }
        }
    }
}