package com.example.a0178_wardrobee.ui.wishlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.data.model.Wishlist
import com.example.a0178_wardrobee.data.model.WishlistStatus
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AddFab
import com.example.a0178_wardrobee.ui.components.AppDialog
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.ConfirmDialog
import com.example.a0178_wardrobee.ui.components.DropdownField
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorBanner
import com.example.a0178_wardrobee.ui.components.ErrorState
import com.example.a0178_wardrobee.ui.components.FilterChipRow
import com.example.a0178_wardrobee.ui.components.FormTextField
import com.example.a0178_wardrobee.ui.components.IconBox
import com.example.a0178_wardrobee.ui.components.ItemCard
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.SearchField
import com.example.a0178_wardrobee.ui.components.ShowMessage
import com.example.a0178_wardrobee.ui.components.WhiteCard
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.TextGray
import com.example.a0178_wardrobee.util.Formatters
import com.example.a0178_wardrobee.util.Validation

// Layar daftar wishlist dengan kolom pencarian nama dan filter status. Tambah dan ubah memakai dialog.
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
        topBar = { AppTopBar(title = "Wishlist", subtitle = "Items you want to buy", onBack = onBack) },
        floatingActionButton = {
            AddFab(
                onClick = {
                    editing = null
                    viewModel.clearFormError()
                    showForm = true
                },
                contentDescription = "Add Wishlist"
            )
        }
    ) { padding ->
        // Daftar yang tampil (sudah disaring sesuai kata kunci dan status)
        val shown = viewModel.filteredItems

        Column(modifier = Modifier.padding(padding)) {
            // Kolom pencarian berdasarkan nama barang
            SearchField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = "Search wishlist",
                modifier = Modifier.padding(
                    start = Dimens.ScreenPadding,
                    end = Dimens.ScreenPadding,
                    top = Dimens.ScreenPadding
                )
            )
            // Filter status: All, Wanted, Bought
            FilterChipRow(
                options = WishlistStatus.all,
                selected = viewModel.statusFilter,
                onSelect = viewModel::onStatusFilterChange,
                modifier = Modifier.padding(start = Dimens.ScreenPadding, end = Dimens.ScreenPadding, top = 12.dp)
            )

            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(state.errorMessage, viewModel::loadWishlists)
                // Pesan berbeda: belum ada wishlist sama sekali, atau hasil pencarian/filter kosong
                state.items.isEmpty() -> EmptyState(
                    icon = Icons.Filled.ShoppingCart,
                    title = "No wishlist yet",
                    message = "Tap + to add clothes you want to buy"
                )
                shown.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Search,
                    title = "No results found",
                    message = "Try another name or status"
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(
                        start = Dimens.ScreenPadding,
                        end = Dimens.ScreenPadding,
                        top = Dimens.ItemSpacing,
                        bottom = Dimens.ListBottomPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing)
                ) {
                    // Ringkasan dari SEMUA wishlist (tidak ikut filter):
                    // total harga barang yang masih diinginkan dan jumlah yang sudah dibeli
                    item {
                        val wanted = state.items.filter { it.status == WishlistStatus.WANTED }
                        val boughtCount = state.items.size - wanted.size
                        WhiteCard {
                            Row {
                                IconBox(icon = Icons.Filled.ShoppingCart)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Total wanted",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextGray
                                    )
                                    Text(
                                        text = Formatters.rupiah(wanted.sumOf { it.harga }),
                                        style = MaterialTheme.typography.headlineSmall,
                                        color = Blue600
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${wanted.size} wanted • $boughtCount bought",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextGray
                                    )
                                }
                            }
                        }
                    }
                    items(shown, key = { it.id ?: 0L }) { wishlist ->
                        val bought = wishlist.status == WishlistStatus.BOUGHT
                        ItemCard(
                            title = wishlist.nama,
                            subtitle = Formatters.rupiah(wishlist.harga),
                            leading = {
                                // Barang yang sudah dibeli: kotak biru tua dengan ikon centang putih
                                if (bought) {
                                    IconBox(
                                        icon = Icons.Filled.CheckCircle,
                                        tint = Color.White,
                                        background = Blue600
                                    )
                                } else {
                                    IconBox(icon = Icons.Filled.ShoppingCart)
                                }
                            },
                            onEdit = {
                                editing = wishlist
                                viewModel.clearFormError()
                                showForm = true
                            },
                            onDelete = { deleting = wishlist }
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            // Bought = chip biru tua, Wanted = chip biru muda
                            if (bought) {
                                Chip(text = wishlist.status, background = Blue600, textColor = Color.White)
                            } else {
                                Chip(text = wishlist.status)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        WishlistFormDialog(
            initial = editing,
            isSaving = viewModel.isSaving,
            serverError = viewModel.formError,
            onChange = viewModel::clearFormError,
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

// Dialog form wishlist: nama, harga, dan status.
// Kolom harga hanya bisa diisi angka, jadi harga negatif atau huruf tidak bisa diketik.
@Composable
private fun WishlistFormDialog(
    initial: Wishlist?,
    isSaving: Boolean,
    serverError: String?,
    onChange: () -> Unit,
    onSave: (nama: String, harga: String, status: String) -> Unit,
    onDismiss: () -> Unit
) {
    var nama by remember { mutableStateOf(initial?.nama ?: "") }
    var harga by remember { mutableStateOf(initial?.harga?.let(Formatters::priceInput) ?: "") }
    var status by remember { mutableStateOf(initial?.status ?: WishlistStatus.WANTED) }
    // Pesan error dari pengecekan di HP
    var namaError by remember { mutableStateOf<String?>(null) }
    var hargaError by remember { mutableStateOf<String?>(null) }

    AppDialog(
        title = if (initial == null) "Add Wishlist" else "Edit Wishlist",
        icon = if (initial == null) Icons.Filled.ShoppingCart else Icons.Filled.Edit,
        confirmText = "Save",
        isLoading = isSaving,
        onConfirm = {
            namaError = Validation.validateText(nama, "Name", Validation.NAME_MAX)
            hargaError = Validation.validatePrice(harga)
            if (namaError == null && hargaError == null) onSave(nama, harga, status)
        },
        onDismiss = onDismiss
    ) {
        FormTextField(
            value = nama,
            onValueChange = {
                nama = it
                namaError = null
                onChange()
            },
            label = "Name",
            placeholder = "e.g. Denim Jacket",
            error = namaError,
            capitalization = KeyboardCapitalization.Words,
            maxLength = Validation.NAME_MAX,
            enabled = !isSaving
        )
        FormTextField(
            value = harga,
            onValueChange = {
                harga = it
                hargaError = null
                onChange()
            },
            label = "Price",
            placeholder = "e.g. 250000",
            error = hargaError,
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done,
            prefix = "Rp",
            maxLength = Validation.PRICE_MAX_DIGITS,
            enabled = !isSaving,
            // Hanya angka yang diterima
            inputFilter = { text -> text.filter { it.isDigit() } }
        )
        DropdownField(
            label = "Status",
            options = WishlistStatus.all,
            selected = status,
            optionLabel = { it },
            onSelect = { status = it },
            enabled = !isSaving
        )
        // Pesan dari server, contoh: gagal menyimpan
        serverError?.let { ErrorBanner(message = it) }
    }
}