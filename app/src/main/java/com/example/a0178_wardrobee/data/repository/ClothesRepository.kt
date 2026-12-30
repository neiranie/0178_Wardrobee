package com.example.a0178_wardrobee.data.repository

import com.example.a0178_wardrobee.data.model.Clothes
import com.example.a0178_wardrobee.data.remote.WardrobeApi

// CRUD Pakaian dan pencarian pakaian berdasarkan nama atau warna
class ClothesRepository(private val api: WardrobeApi) {

    // search kosong = ambil semua pakaian.
    // Tanda koma, kurung, dan bintang dibuang dulu karena dipakai sebagai tanda khusus di filter server.
    suspend fun getClothes(search: String = ""): Result<List<Clothes>> {
        val keyword = search.trim().filterNot { it in ",()*" }
        val filter = keyword.takeIf { it.isNotEmpty() }
            ?.let { "(nama.ilike.*$it*,warna.ilike.*$it*)" }
        return apiCall("Failed to load clothes") { api.getClothes(or = filter) }
    }

    // Mengambil satu pakaian untuk diisi ke form ubah
    suspend fun getClothesById(id: Long): Result<Clothes> =
        apiCall("Failed to load clothes") { api.getClothes(id = "eq.$id") }
            .mapCatching { it.firstOrNull() ?: throw Exception("Clothes not found") }

    // Menambah pakaian baru
    suspend fun addClothes(clothes: Clothes): Result<Unit> =
        apiCall("Failed to add clothes") { api.addClothes(clothes) }

    // Mengubah pakaian. id, categories, dan createdAt dikosongkan karena tidak boleh ikut dikirim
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