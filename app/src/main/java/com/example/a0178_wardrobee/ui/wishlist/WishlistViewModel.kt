package com.example.a0178_wardrobee.ui.wishlist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.model.Wishlist
import com.example.a0178_wardrobee.data.repository.WishlistRepository
import com.example.a0178_wardrobee.ui.components.ListUiState
import com.example.a0178_wardrobee.util.Validation
import kotlinx.coroutines.launch

// Logika CRUDS Wishlist: lihat, tambah, ubah (termasuk status), hapus, cari nama, dan filter status
class WishlistViewModel(private val repository: WishlistRepository) : ViewModel() {

    // Status daftar (isi data, loading, error). private set: hanya bisa diubah dari ViewModel ini
    var uiState by mutableStateOf(ListUiState<Wishlist>())
        private set

    // Kata kunci pencarian yang diketik pengguna
    var searchQuery by mutableStateOf("")
        private set

    // Status yang dipilih di filter (Wanted atau Bought). null = semua status (All)
    var statusFilter by mutableStateOf<String?>(null)
        private set

    // Daftar yang ditampilkan: cocok dengan kata kunci nama DAN status yang dipilih
    val filteredItems: List<Wishlist>
        get() {
            val keyword = searchQuery.trim()
            return uiState.items.filter { wishlist ->
                (keyword.isEmpty() || wishlist.nama.contains(keyword, ignoreCase = true)) &&
                        (statusFilter == null || wishlist.status == statusFilter)
            }
        }

    // Pesan singkat untuk ditampilkan sebagai Toast
    var message by mutableStateOf<String?>(null)
        private set

    // true saat data dialog sedang dikirim ke server (tombol Save menampilkan loading)
    var isSaving by mutableStateOf(false)
        private set

    // Pesan error dari server di dalam dialog form
    var formError by mutableStateOf<String?>(null)
        private set

    // Mengambil semua wishlist dari server
    fun loadWishlists() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getWishlists()
                .onSuccess { uiState = ListUiState(items = it, isLoading = false) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    // Menyimpan kata kunci baru, daftar langsung tersaring
    fun onSearchChange(value: String) {
        searchQuery = value.take(50)
    }

    // Mengganti status filter (null = All)
    fun onStatusFilterChange(status: String?) {
        statusFilter = status
    }

    // id null = tambah, id terisi = ubah.
    // Nama dan harga sudah dicek di dialog, di sini dicek sekali lagi sebelum dikirim.
    fun saveWishlist(id: Long?, nama: String, harga: String, status: String, onSuccess: () -> Unit) {
        if (isSaving) return

        val error = Validation.validateText(nama, "Name", Validation.NAME_MAX)
            ?: Validation.validatePrice(harga)
        if (error != null) {
            formError = error
            return
        }

        val wishlist = Wishlist(nama = nama.trim(), harga = harga.trim().toDouble(), status = status)

        viewModelScope.launch {
            isSaving = true
            formError = null
            val result = if (id == null) {
                repository.addWishlist(wishlist)
            } else {
                repository.updateWishlist(id, wishlist)
            }
            isSaving = false
            result
                .onSuccess {
                    message = if (id == null) "Wishlist added" else "Wishlist updated"
                    onSuccess()
                    loadWishlists()
                }
                .onFailure { formError = it.message }
        }
    }

    // Menghapus wishlist, lalu memuat ulang daftar
    fun deleteWishlist(id: Long) {
        viewModelScope.launch {
            repository.deleteWishlist(id)
                .onSuccess {
                    message = "Wishlist deleted"
                    loadWishlists()
                }
                .onFailure { message = it.message }
        }
    }

    // Menghapus pesan error dialog (saat dialog dibuka atau kolom diketik)
    fun clearFormError() {
        formError = null
    }

    // Menghapus pesan setelah Toast ditampilkan, supaya tidak muncul lagi
    fun clearMessage() {
        message = null
    }
}