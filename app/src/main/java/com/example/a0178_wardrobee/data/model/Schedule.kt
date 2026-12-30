package com.example.a0178_wardrobee.data.model

import com.google.gson.annotations.SerializedName

// Tabel schedules (Jadwal Outfit)
data class Schedule(
    val id: Long? = null,
    @SerializedName("outfit_id") val outfitId: Long,
    val tanggal: String, // format yyyy-MM-dd, contoh 2026-12-01
    val acara: String,
    val catatan: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    // Nama outfit dan pakaian di dalamnya, diambil bersama data jadwal
    val outfits: OutfitName? = null
)

// Ringkasan outfit untuk jadwal: nama outfit dan daftar pakaiannya
data class OutfitName(
    val nama: String,
    @SerializedName("outfit_items") val outfitItems: List<ScheduleItem>? = null
) {
    // Gabungan nama pakaian, contoh: "Kemeja Putih, Celana Hitam"
    val clothesNames: String
        get() = outfitItems.orEmpty().mapNotNull { it.clothes?.nama }.joinToString(", ")
}

// Satu pakaian di dalam outfit (hanya namanya)
data class ScheduleItem(
    val clothes: ClothesNameOnly? = null
)

// Hanya nama pakaian, untuk ditampilkan di jadwal dan file
data class ClothesNameOnly(
    val nama: String
)