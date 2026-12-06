package com.example.a0178_wardrobee.data.model

import com.google.gson.annotations.SerializedName

// Tabel outfits (Outfit)
data class Outfit(
    val id: Long? = null,
    val nama: String,
    val tema: String,
    val catatan: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    // Daftar pakaian di dalam outfit (REQ-OUT-02)
    @SerializedName("outfit_items") val outfitItems: List<OutfitItem>? = null
)

// Tabel outfit_items (penghubung outfit dan pakaian)
data class OutfitItem(
    val id: Long? = null,
    @SerializedName("outfit_id") val outfitId: Long,
    @SerializedName("clothes_id") val clothesId: Long,
    val clothes: Clothes? = null
)

// Pilihan tema sesuai REQ-OUT-06
object OutfitTheme {
    val all = listOf("Campus", "Hangout", "Formal", "Wedding", "Casual")
}