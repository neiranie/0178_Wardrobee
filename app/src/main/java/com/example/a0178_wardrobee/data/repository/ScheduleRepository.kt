package com.example.a0178_wardrobee.data.repository

import com.example.a0178_wardrobee.data.model.Schedule
import com.example.a0178_wardrobee.data.remote.WardrobeApi

// CRUD Jadwal Outfit
class ScheduleRepository(private val api: WardrobeApi) {

    // Mengambil semua jadwal, diurutkan dari tanggal paling awal
    suspend fun getSchedules(): Result<List<Schedule>> =
        apiCall("Failed to load schedules") { api.getSchedules() }

    // Jadwal pada satu tanggal (format yyyy-MM-dd), dipakai di Home untuk outfit hari ini
    suspend fun getSchedulesByDate(tanggal: String): Result<List<Schedule>> =
        apiCall("Failed to load schedules") { api.getSchedules(tanggal = "eq.$tanggal") }

    // Mengambil satu jadwal untuk diisi ke form ubah
    suspend fun getScheduleById(id: Long): Result<Schedule> =
        apiCall("Failed to load schedule") { api.getSchedules(id = "eq.$id") }
            .mapCatching { it.firstOrNull() ?: throw Exception("Schedule not found") }

    // Menambah jadwal baru
    suspend fun addSchedule(schedule: Schedule): Result<Unit> =
        apiCall("Failed to add schedule") { api.addSchedule(schedule) }

    // Mengubah jadwal. id, outfits, dan createdAt dikosongkan karena tidak boleh ikut dikirim
    suspend fun updateSchedule(id: Long, schedule: Schedule): Result<Unit> =
        apiCall("Failed to update schedule") {
            api.updateSchedule("eq.$id", schedule.copy(id = null, outfits = null, createdAt = null))
        }

    // Menghapus jadwal
    suspend fun deleteSchedule(id: Long): Result<Unit> =
        apiCall("Failed to delete schedule") { api.deleteSchedule("eq.$id") }
}