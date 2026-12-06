package com.example.a0178_wardrobee.data.model

import com.google.gson.annotations.SerializedName

// Tabel categories (Kategori)
data class Category(
    val id: Long? = null,
    val nama: String,
    @SerializedName("created_at") val createdAt: String? = null
)