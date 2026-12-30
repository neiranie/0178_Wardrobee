package com.example.a0178_wardrobee.data.local

import android.content.Context
import com.example.a0178_wardrobee.data.model.Schedule
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

// Menyimpan dan membaca jadwal outfit di file lokal HP.
// Nama file: jadwal_outfit_<id_user>.txt di folder internal aplikasi (filesDir).
// Format satu baris: tanggal | acara | nama outfit | pakaian 1, pakaian 2
class ScheduleFileManager(private val context: Context) {

    // Menentukan lokasi file jadwal milik pengguna tertentu
    private fun getFile(userId: String): File =
        File(context.filesDir, "jadwal_outfit_$userId.txt")

    // Menulis semua jadwal ke file (isi lama diganti)
    suspend fun saveSchedules(userId: String, schedules: List<Schedule>) {
        // Dispatchers.IO: proses baca/tulis file dijalankan di thread terpisah supaya aplikasi tidak macet
        withContext(Dispatchers.IO) {
            // Ubah setiap jadwal menjadi satu baris teks
            val lines = schedules.joinToString("\n") { schedule ->
                val outfitName = schedule.outfits?.nama ?: "-"
                val clothesNames = schedule.outfits?.clothesNames?.ifBlank { "-" } ?: "-"
                "${schedule.tanggal} | ${schedule.acara} | $outfitName | $clothesNames"
            }
            getFile(userId).writeText(lines)
        }
    }

    // Membaca isi file. Mengembalikan null kalau file belum pernah dibuat
    suspend fun readSchedules(userId: String): List<String>? =
        withContext(Dispatchers.IO) {
            val file = getFile(userId)
            if (!file.exists()) null else file.readLines().filter { it.isNotBlank() }
        }
}