package com.example.a0178_wardrobee.ui.clothes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.data.model.Clothes
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AddFab
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.ConfirmDialog
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorState
import com.example.a0178_wardrobee.ui.components.IconBox
import com.example.a0178_wardrobee.ui.components.ItemCard
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.SearchField
import com.example.a0178_wardrobee.ui.components.ShowMessage
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.TextGray

// Layar daftar pakaian dengan kolom pencarian (menu bawah: Clothes)
@Composable
fun ClothesScreen(
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: ClothesViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.uiState
    var deleting by remember { mutableStateOf<Clothes?>(null) }

    LaunchedEffect(Unit) { viewModel.loadClothes() }
    ShowMessage(viewModel.message, viewModel::clearMessage)

    Scaffold(
        topBar = { AppTopBar(title = "Clothes", subtitle = "Your wardrobe collection") },
        floatingActionButton = { AddFab(onClick = onAdd, contentDescription = "Add Clothes") }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Kolom pencarian berdasarkan nama atau warna pakaian
            SearchField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = "Search by name or color",
                modifier = Modifier.padding(
                    start = Dimens.ScreenPadding,
                    end = Dimens.ScreenPadding,
                    top = Dimens.ScreenPadding
                )
            )

            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(state.errorMessage, viewModel::loadClothes)
                // Pesan berbeda: belum ada pakaian sama sekali, atau hasil pencarian kosong
                state.items.isEmpty() && viewModel.searchQuery.isBlank() -> EmptyState(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = "No clothes yet",
                    message = "Tap + to add your first clothes"
                )
                state.items.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Search,
                    title = "No results found",
                    message = "Try another name or color"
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
                    // Jumlah pakaian yang tampil
                    item {
                        Text(
                            text = "${state.items.size} items",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextGray
                        )
                    }
                    items(state.items, key = { it.id ?: 0L }) { clothes ->
                        ItemCard(
                            title = clothes.nama,
                            subtitle = "${clothes.warna} • Size ${clothes.ukuran}",
                            leading = { IconBox(icon = Icons.AutoMirrored.Filled.List) },
                            onEdit = { clothes.id?.let(onEdit) },
                            onDelete = { deleting = clothes }
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            // Nama kategori pakaian
                            Chip(text = clothes.categories?.nama ?: "-")
                        }
                    }
                }
            }
        }
    }

    // Dialog konfirmasi hapus
    deleting?.let { clothes ->
        ConfirmDialog(
            title = "Delete Clothes",
            message = "Delete \"${clothes.nama}\"? Clothes that are still used in an outfit cannot be deleted.",
            onConfirm = {
                clothes.id?.let(viewModel::deleteClothes)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}