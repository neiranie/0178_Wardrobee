package com.example.a0178_wardrobee.data.repository

import com.example.a0178_wardrobee.data.model.Outfit
import com.example.a0178_wardrobee.data.model.OutfitItem
import com.example.a0178_wardrobee.data.remote.WardrobeApi

// CRUD Outfit beserta daftar pakaian di dalamnya (tabel outfit_items)
class OutfitRepository(private val api: WardrobeApi) {

    // Mengambil semua outfit beserta pakaiannya
    suspend fun getOutfits(): Result<List<Outfit>> =
        apiCall("Failed to load outfits") { api.getOutfits() }

    // Mengambil satu outfit untuk diisi ke form ubah
    suspend fun getOutfitById(id: Long): Result<Outfit> =
        apiCall("Failed to load outfit") { api.getOutfits(id = "eq.$id") }
            .mapCatching { it.firstOrNull() ?: throw Exception("Outfit not found") }

    // Langkah tambah outfit: simpan outfit dulu untuk mendapat id, lalu simpan pakaiannya
    suspend fun addOutfit(outfit: Outfit, clothesIds: List<Long>): Result<Unit> {
        val created = apiCall("Failed to add outfit") { api.addOutfit(outfit) }
        val outfitId = created.getOrNull()?.firstOrNull()?.id
            ?: return Result.failure(created.exceptionOrNull() ?: Exception("Failed to add outfit"))
        return saveItems(outfitId, clothesIds)
    }

    // Langkah ubah outfit: ubah data outfit, hapus pakaian lama, lalu simpan pakaian baru
    suspend fun updateOutfit(id: Long, outfit: Outfit, clothesIds: List<Long>): Result<Unit> {
        val updated = apiCall("Failed to update outfit") {
            api.updateOutfit("eq.$id", outfit.copy(id = null, outfitItems = null, createdAt = null))
        }
        if (updated.isFailure) return updated

        val removed = apiCall("Failed to update outfit clothes") { api.deleteOutfitItems("eq.$id") }
        if (removed.isFailure) return removed

        return saveItems(id, clothesIds)
    }

    // Menyimpan daftar pakaian ke tabel outfit_items untuk outfit tertentu
    private suspend fun saveItems(outfitId: Long, clothesIds: List<Long>): Result<Unit> =
        apiCall("Failed to save outfit clothes") {
            api.addOutfitItems(clothesIds.map { OutfitItem(outfitId = outfitId, clothesId = it) })
        }

    // Outfit yang masih dipakai di jadwal tidak bisa dihapus.
    // Isi outfit_items ikut terhapus otomatis (on delete cascade).
    suspend fun deleteOutfit(id: Long): Result<Unit> =
        apiCall("Failed to delete outfit", onConflict = { "Outfit is still used in a schedule" }) {
            api.deleteOutfit("eq.$id")
        }
}