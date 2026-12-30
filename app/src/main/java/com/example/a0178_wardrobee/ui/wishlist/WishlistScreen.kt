package com.example.a0178_wardrobee.ui.wishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.data.model.Wishlist
import com.example.a0178_wardrobee.data.model.WishlistStatus
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.ConfirmDialog
import com.example.a0178_wardrobee.ui.components.DropdownField
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorState
import com.example.a0178_wardrobee.ui.components.FormTextField
import com.example.a0178_wardrobee.ui.components.ItemCard
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.ShowMessage
import com.example.a0178_wardrobee.ui.components.WhiteCard
import com.example.a0178_wardrobee.ui.theme.SuccessGreen
import com.example.a0178_wardrobee.ui.theme.SuccessGreenLight
import com.example.a0178_wardrobee.util.Formatters

// Layar daftar wishlist. Tambah dan ubah memakai dialog.
@Composable
fun WishlistScreen(
    onBack: () -> Unit,
    viewModel: WishlistViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.uiState
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Wishlist?>(null) }
    var deleting by remember { mutableStateOf<Wishlist?>(null) }

    LaunchedEffect(Unit) { viewModel.loadWishlists() }
    ShowMessage(viewModel.message, viewModel::clearMessage)

    Scaffold(
        topBar = { AppTopBar(title = "Wishlist", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editing = null
                showForm = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Add Wishlist")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            state.errorMessage != null -> ErrorState(
                message = state.errorMessage,
                onRetry = viewModel::loadWishlists,
                modifier = Modifier.padding(padding)
            )
            state.items.isEmpty() -> EmptyState("No wishlist yet", Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Ringkasan total harga barang yang masih diinginkan
                item {
                    val totalWanted = state.items
                        .filter { it.status == WishlistStatus.WANTED }
                        .sumOf { it.harga }
                    WhiteCard {
                        Text(
                            text = "Total wanted",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = Formatters.rupiah(totalWanted),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                }
                items(state.items, key = { it.id ?: 0L }) { wishlist ->
                    val bought = wishlist.status == WishlistStatus.BOUGHT
                    ItemCard(
                        title = wishlist.nama,
                        subtitle = Formatters.rupiah(wishlist.harga),
                        onEdit = {
                            editing = wishlist
                            showForm = true
                        },
                        onDelete = { deleting = wishlist }
                    ) {
                        Spacer(modifier = Modifier.height(6.dp))
                        // Warna hijau untuk Bought, biru untuk Wanted
                        if (bought) {
                            Chip(text = wishlist.status, background = SuccessGreenLight, textColor = SuccessGreen)
                        } else {
                            Chip(text = wishlist.status)
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        WishlistFormDialog(
            initial = editing,
            onSave = { nama, harga, status ->
                viewModel.saveWishlist(editing?.id, nama, harga, status) { showForm = false }
            },
            onDismiss = { showForm = false }
        )
    }

    deleting?.let { wishlist ->
        ConfirmDialog(
            title = "Delete Wishlist",
            message = "Delete \"${wishlist.nama}\"?",
            onConfirm = {
                wishlist.id?.let(viewModel::deleteWishlist)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

// Dialog form wishlist: nama, harga, dan status
@Composable
private fun WishlistFormDialog(
    initial: Wishlist?,
    onSave: (nama: String, harga: String, status: String) -> Unit,
    onDismiss: () -> Unit
) {
    var nama by remember { mutableStateOf(initial?.nama ?: "") }
    var harga by remember { mutableStateOf(initial?.harga?.let(Formatters::priceInput) ?: "") }
    var status by remember { mutableStateOf(initial?.status ?: WishlistStatus.WANTED) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Wishlist" else "Edit Wishlist") },
        text = {
            Column {
                FormTextField(value = nama, onValueChange = { nama = it }, label = "Name", error = null)
                FormTextField(
                    value = harga,
                    onValueChange = { harga = it },
                    label = "Price (Rp)",
                    error = null,
                    keyboardType = KeyboardType.Number
                )
                DropdownField(
                    label = "Status",
                    options = WishlistStatus.all,
                    selected = status,
                    optionLabel = { it },
                    onSelect = { status = it }
                )
            }
        },
        confirmButton = { TextButton(onClick = { onSave(nama, harga, status) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}