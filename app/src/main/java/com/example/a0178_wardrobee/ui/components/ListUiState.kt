package com.example.a0178_wardrobee.ui.components

// Keadaan layar daftar (dipakai di semua layar CRUD):
// isi daftar, sedang memuat atau tidak, dan pesan error kalau gagal
data class ListUiState<T>(
    val items: List<T> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)