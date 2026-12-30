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

// Logika CRUD Wishlist: lihat, tambah, ubah (termasuk status), hapus
class WishlistViewModel(private val repository: WishlistRepository) : ViewModel() {

    var uiState by mutableStateOf(ListUiState<Wishlist>())
        private set

    var message by mutableStateOf<String?>(null)
        private set

    fun loadWishlists() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            repository.getWishlists()
                .onSuccess { uiState = ListUiState(items = it, isLoading = false) }
                .onFailure { uiState = uiState.copy(isLoading = false, errorMessage = it.message) }
        }
    }

    // id null = tambah, id terisi = ubah
    fun saveWishlist(id: Long?, nama: String, harga: String, status: String, onSuccess: () -> Unit) {
        val error = Validation.validateRequired(nama, "Name") ?: Validation.validatePrice(harga)
        if (error != null) {
            message = error
            return
        }

        val wishlist = Wishlist(nama = nama.trim(), harga = harga.trim().toDouble(), status = status)

        viewModelScope.launch {
            val result = if (id == null) {
                repository.addWishlist(wishlist)
            } else {
                repository.updateWishlist(id, wishlist)
            }
            result
                .onSuccess {
                    message = if (id == null) "Wishlist added" else "Wishlist updated"
                    onSuccess()
                    loadWishlists()
                }
                .onFailure { message = it.message }
        }
    }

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

    fun clearMessage() {
        message = null
    }
}