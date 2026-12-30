package com.example.a0178_wardrobee.data.repository

import com.example.a0178_wardrobee.data.model.Clothes
import com.example.a0178_wardrobee.data.remote.WardrobeApi

// CRUD Pakaian dan pencarian pakaian berdasarkan nama
class ClothesRepository(private val api: WardrobeApi) {

    // search kosong = ambil semua pakaian
    suspend fun getClothes(search: String = ""): Result<List<Clothes>> {
        val filter = search.trim().takeIf { it.isNotEmpty() }?.let { "ilike.*$it*" }
        return apiCall("Failed to load clothes") { api.getClothes(nama = filter) }
    }

    suspend fun getClothesById(id: Long): Result<Clothes> =
        apiCall("Failed to load clothes") { api.getClothes(id = "eq.$id") }
            .mapCatching { it.firstOrNull() ?: throw Exception("Clothes not found") }

    suspend fun addClothes(clothes: Clothes): Result<Unit> =
        apiCall("Failed to add clothes") { api.addClothes(clothes) }

    suspend fun updateClothes(id: Long, clothes: Clothes): Result<Unit> =
        apiCall("Failed to update clothes") {
            api.updateClothes("eq.$id", clothes.copy(id = null, categories = null, createdAt = null))
        }

    // Pakaian yang masih dipakai di outfit tidak bisa dihapus
    suspend fun deleteClothes(id: Long): Result<Unit> =
        apiCall("Failed to delete clothes", onConflict = { "Clothes is still used in an outfit" }) {
            api.deleteClothes("eq.$id")
        }
}