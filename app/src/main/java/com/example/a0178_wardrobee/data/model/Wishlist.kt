package com.example.a0178_wardrobee.data.model

import com.google.gson.annotations.SerializedName

// Tabel wishlists (Wishlist)
data class Wishlist(
    val id: Long? = null,
    val nama: String,
    val harga: Double,
    val status: String = WishlistStatus.WANTED,
    @SerializedName("created_at") val createdAt: String? = null
)

// Pilihan status sesuai REQ-WSH-06
object WishlistStatus {
    const val WANTED = "Wanted"
    const val BOUGHT = "Bought"
    val all = listOf(WANTED, BOUGHT)
}