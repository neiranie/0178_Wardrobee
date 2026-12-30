package com.example.a0178_wardrobee.data.model

import com.google.gson.annotations.SerializedName

// Tabel clothes (Pakaian)
data class Clothes(
    val id: Long? = null,
    @SerializedName("category_id") val categoryId: Long,
    val nama: String,
    val warna: String,
    val ukuran: String,
    @SerializedName("created_at") val createdAt: String? = null,
    // Nama kategori, diambil bersama data pakaian
    val categories: CategoryName? = null
)

// Hanya nama kategori, untuk ditampilkan di daftar pakaian
data class CategoryName(
    val nama: String
)