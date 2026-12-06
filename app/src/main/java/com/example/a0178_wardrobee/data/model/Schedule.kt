package com.example.a0178_wardrobee.data.model

import com.google.gson.annotations.SerializedName

// Tabel schedules (Jadwal Outfit)
data class Schedule(
    val id: Long? = null,
    @SerializedName("outfit_id") val outfitId: Long,
    val tanggal: String, // format: yyyy-MM-dd, contoh 2026-12-01
    val acara: String,
    val catatan: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    // Nama outfit, diambil bersama data jadwal (REQ-SCH-02)
    val outfits: OutfitName? = null
)

data class OutfitName(
    val nama: String
)