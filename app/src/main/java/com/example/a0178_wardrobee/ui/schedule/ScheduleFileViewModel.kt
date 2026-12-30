package com.example.a0178_wardrobee.ui.schedule

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.local.ScheduleFileManager
import com.example.a0178_wardrobee.data.repository.AuthRepository
import kotlinx.coroutines.launch

// Isi file jadwal yang dibaca dari HP
data class ScheduleFileState(
    val lines: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

// Logika membaca file jadwal_outfit_<id_user>.txt
class ScheduleFileViewModel(
    private val authRepository: AuthRepository,
    private val fileManager: ScheduleFileManager
) : ViewModel() {

    // Isi file saat ini
    var state by mutableStateOf(ScheduleFileState())
        private set

    // Membaca file jadwal milik pengguna yang sedang login
    fun loadFile() {
        viewModelScope.launch {
            state = ScheduleFileState(isLoading = true)
            val userId = authRepository.getUserId()
            if (userId == null) {
                state = ScheduleFileState(isLoading = false, errorMessage = "Session expired")
                return@launch
            }

            state = try {
                val lines = fileManager.readSchedules(userId)
                // null berarti file belum pernah dibuat (belum pernah klik simpan ke file)
                if (lines == null) {
                    ScheduleFileState(isLoading = false, errorMessage = "Schedule file not found")
                } else {
                    ScheduleFileState(lines = lines, isLoading = false)
                }
            } catch (e: Exception) {
                ScheduleFileState(isLoading = false, errorMessage = "Failed to read file")
            }
        }
    }
}