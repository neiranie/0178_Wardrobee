package com.example.a0178_wardrobee.ui.schedule

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.local.ScheduleFileManager
import com.example.a0178_wardrobee.data.model.Schedule
import com.example.a0178_wardrobee.data.repository.AuthRepository
import com.example.a0178_wardrobee.data.repository.ScheduleRepository
import com.example.a0178_wardrobee.ui.components.ListUiState
import kotlinx.coroutines.launch

// Logika daftar jadwal: lihat, cari (acara atau nama outfit), hapus, dan simpan semua jadwal ke file
class ScheduleViewModel(
    private val repository: ScheduleRepository,
    private val authRepository: AuthRepository,
    private val fileManager: ScheduleFileManager
) : ViewModel() {

    // Status daftar (isi data, loading, error). private set: hanya bisa diubah dari ViewModel ini
    var uiState by mutableStateOf(ListUiState<Schedule>())
        private set

    // Kata kunci pencarian yang diketik pengguna
    var searchQuery by mutableStateOf("")
        private set

    // Daftar yang ditampilkan: jadwal yang acara atau nama outfitnya mengandung kata kunci.
    // Urutan tanggal dari server tetap dipakai.
    val filteredItems: List<Schedule>
        get() {
            val keyword = searchQuery.trim()
            if (keyword.isEmpty()) return uiState.items
            return uiState.items.filter {
                it.acara.contains(keyword, ignoreCase = true) ||
                        (it.outfits?.nama ?: "").contains(keyword, ignoreCase = true)
            }
        }

    // Pesan singkat untuk ditampilkan sebagai Toast
    var message by mutableStateOf<String?>(null)
        private set

    // Mengambil semua jadwal dari server
    fun loadSchedules() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getSchedules()
                .onSuccess { uiState = ListUiState(items = it, isLoading = false) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    // Menyimpan kata kunci baru, daftar langsung tersaring
    fun onSearchChange(value: String) {
        searchQuery = value.take(50)
    }

    // Menghapus jadwal, lalu memuat ulang daftar
    fun deleteSchedule(id: Long) {
        viewModelScope.launch {
            repository.deleteSchedule(id)
                .onSuccess {
                    message = "Schedule deleted"
                    loadSchedules()
                }
                .onFailure { message = it.message }
        }
    }

    // Ambil jadwal terbaru dari server, lalu tulis ke file jadwal_outfit_<id_user>.txt
    fun saveToFile() {
        viewModelScope.launch {
            val userId = authRepository.getUserId()
            if (userId == null) {
                message = "Session expired"
                return@launch
            }

            val schedules = repository.getSchedules().getOrElse {
                message = it.message
                return@launch
            }
            if (schedules.isEmpty()) {
                message = "No schedules to save"
                return@launch
            }

            try {
                fileManager.saveSchedules(userId, schedules)
                message = "Schedules saved to file"
            } catch (e: Exception) {
                message = "Failed to save file"
            }
        }
    }

    // Menghapus pesan setelah Toast ditampilkan, supaya tidak muncul lagi
    fun clearMessage() {
        message = null
    }
}