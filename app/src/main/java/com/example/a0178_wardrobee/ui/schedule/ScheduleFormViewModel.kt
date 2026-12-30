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
    val originalTanggal: String? = null, // tanggal lama saat mode ubah (boleh tetap disimpan walau sudah lewat)
    val acara: String = "",
    val outfitId: Long? = null,
    val catatan: String = "",
    val outfits: List<Outfit> = emptyList(),
    val tanggalError: String? = null,
    val acaraError: String? = null,
    val outfitError: String? = null,
    val catatanError: String? = null,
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

    // Isi form saat ini
    var state by mutableStateOf(ScheduleFormState())
        private set

    // id jadwal yang sedang diubah (null jika tambah baru)
    private var editId: Long? = null
    // Penanda supaya data tidak diambil ulang saat layar diputar
    private var loaded = false

    // id null = tambah jadwal, id terisi = ambil data jadwal untuk diubah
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

            // Kalau mode ubah, isi form dengan data jadwal lama
            if (id != null) {
                scheduleRepository.getScheduleById(id)
                    .onSuccess { schedule ->
                        newState = newState.copy(
                            tanggal = schedule.tanggal,
                            originalTanggal = schedule.tanggal,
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

    // Dipanggil saat tanggal dipilih dari kalender
    fun onTanggalChange(value: String) {
        state = state.copy(tanggal = value, tanggalError = null)
    }

    // Dipanggil saat kolom acara diketik
    fun onAcaraChange(value: String) {
        state = state.copy(acara = value, acaraError = null)
    }

    // Dipanggil saat outfit dipilih dari dropdown
    fun onOutfitChange(outfit: Outfit) {
        state = state.copy(outfitId = outfit.id, outfitError = null)
    }

    // Dipanggil saat kolom catatan diketik (catatan boleh kosong)
    fun onCatatanChange(value: String) {
        state = state.copy(catatan = value, catatanError = null)
    }

    // Cek form, lalu tambah atau ubah jadwal sesuai mode
    fun save() {
        // Cegah klik berulang saat data masih dikirim
        if (state.isSaving) return

        // Tanggal tidak boleh lewat (kecuali tanggal lama saat mengubah jadwal)
        val tanggalError = Validation.validateScheduleDate(state.tanggal, state.originalTanggal)
        val acaraError = Validation.validateText(state.acara, "Event", Validation.EVENT_MAX)
        val outfitError = if (state.outfitId == null) "Outfit is required" else null
        val catatanError = Validation.validateOptional(state.catatan, "Notes", Validation.NOTES_MAX)

        if (tanggalError != null || acaraError != null || outfitError != null || catatanError != null) {
            state = state.copy(
                tanggalError = tanggalError,
                acaraError = acaraError,
                outfitError = outfitError,
                catatanError = catatanError
            )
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