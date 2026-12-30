package com.example.a0178_wardrobee.data.repository

import com.example.a0178_wardrobee.data.model.Wishlist
import com.example.a0178_wardrobee.data.remote.WardrobeApi

// CRUD Wishlist
class WishlistRepository(private val api: WardrobeApi) {

    // Mengambil semua wishlist
    suspend fun getWishlists(): Result<List<Wishlist>> =
        apiCall("Failed to load wishlist") { api.getWishlists() }

    // Menambah wishlist baru
    suspend fun addWishlist(wishlist: Wishlist): Result<Unit> =
        apiCall("Failed to add wishlist") { api.addWishlist(wishlist) }

    // Mengubah wishlist. id dan createdAt dikosongkan karena tidak boleh ikut dikirim
    suspend fun updateWishlist(id: Long, wishlist: Wishlist): Result<Unit> =
        apiCall("Failed to update wishlist") {
            api.updateWishlist("eq.$id", wishlist.copy(id = null, createdAt = null))
        }

    // Menghapus wishlist
    suspend fun deleteWishlist(id: Long): Result<Unit> =
        apiCall("Failed to delete wishlist") { api.deleteWishlist("eq.$id") }
}