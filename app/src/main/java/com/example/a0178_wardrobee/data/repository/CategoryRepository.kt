package com.example.a0178_wardrobee.data.repository

import com.example.a0178_wardrobee.data.model.Category
import com.example.a0178_wardrobee.data.remote.WardrobeApi

// CRUD Kategori
class CategoryRepository(private val api: WardrobeApi) {

    // Mengambil semua kategori milik pengguna
    suspend fun getCategories(): Result<List<Category>> =
        apiCall("Failed to load categories") { api.getCategories() }

    // Nama kategori tidak boleh sama dalam satu akun (unique di database)
    suspend fun addCategory(nama: String): Result<Unit> =
        apiCall("Failed to add category", onConflict = { "Category already exists" }) {
            api.addCategory(Category(nama = nama))
        }

    // Mengubah nama kategori, nama baru juga tidak boleh sama dengan kategori lain
    suspend fun updateCategory(id: Long, nama: String): Result<Unit> =
        apiCall("Failed to update category", onConflict = { "Category already exists" }) {
            api.updateCategory("eq.$id", Category(nama = nama))
        }

    // Kategori yang masih dipakai pakaian tidak bisa dihapus (foreign key di database)
    suspend fun deleteCategory(id: Long): Result<Unit> =
        apiCall("Failed to delete category", onConflict = { "Category is still used by clothes" }) {
            api.deleteCategory("eq.$id")
        }
}