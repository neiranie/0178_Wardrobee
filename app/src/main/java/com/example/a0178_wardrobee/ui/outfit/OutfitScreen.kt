package com.example.a0178_wardrobee.ui.outfit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.data.model.Outfit
import com.example.a0178_wardrobee.data.model.OutfitTheme
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AddFab
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.ConfirmDialog
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorState
import com.example.a0178_wardrobee.ui.components.FilterChipRow
import com.example.a0178_wardrobee.ui.components.IconBox
import com.example.a0178_wardrobee.ui.components.ItemCard
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.SearchField
import com.example.a0178_wardrobee.ui.components.ShowMessage
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.TextGray

// Layar daftar outfit (menu bawah: Outfits) dengan kolom pencarian nama dan filter tema
@Composable
fun OutfitScreen(
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    viewModel: OutfitViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.uiState
    var deleting by remember { mutableStateOf<Outfit?>(null) }

    LaunchedEffect(Unit) { viewModel.loadOutfits() }
    ShowMessage(viewModel.message, viewModel::clearMessage)

    Scaffold(
        topBar = { AppTopBar(title = "Outfits", subtitle = "Mix and match your clothes") },
        floatingActionButton = { AddFab(onClick = onAdd, contentDescription = "Add Outfit") }
    ) { padding ->
        // Daftar yang tampil (sudah disaring sesuai kata kunci dan tema)
        val shown = viewModel.filteredItems

        Column(modifier = Modifier.padding(padding)) {
            // Kolom pencarian berdasarkan nama outfit
            SearchField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = "Search outfits",
                modifier = Modifier.padding(
                    start = Dimens.ScreenPadding,
                    end = Dimens.ScreenPadding,
                    top = Dimens.ScreenPadding
                )
            )
            // Filter tema: All, Campus, Hangout, Formal, Wedding, Casual
            FilterChipRow(
                options = OutfitTheme.all,
                selected = viewModel.themeFilter,
                onSelect = viewModel::onThemeFilterChange,
                modifier = Modifier.padding(start = Dimens.ScreenPadding, end = Dimens.ScreenPadding, top = 12.dp)
            )

            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(state.errorMessage, viewModel::loadOutfits)
                // Pesan berbeda: belum ada outfit sama sekali, atau hasil pencarian/filter kosong
                state.items.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Favorite,
                    title = "No outfits yet",
                    message = "Tap + to create an outfit from your clothes"
                )
                shown.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Search,
                    title = "No results found",
                    message = "Try another name or theme"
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
                    items(shown, key = { it.id ?: 0L }) { outfit ->
                        // Daftar nama pakaian di dalam outfit
                        val clothesNames = outfit.outfitItems.orEmpty()
                            .mapNotNull { it.clothes?.nama }
                            .joinToString(", ")

                        ItemCard(
                            title = outfit.nama,
                            subtitle = clothesNames.ifBlank { "No clothes" },
                            leading = { IconBox(icon = Icons.Filled.Favorite) },
                            onEdit = { outfit.id?.let(onEdit) },
                            onDelete = { deleting = outfit }
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Chip(text = outfit.tema)
                            if (!outfit.catatan.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = outfit.catatan,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextGray,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog konfirmasi hapus
    deleting?.let { outfit ->
        ConfirmDialog(
            title = "Delete Outfit",
            message = "Delete \"${outfit.nama}\"? Outfits that are still used in a schedule cannot be deleted.",
            onConfirm = {
                outfit.id?.let(viewModel::deleteOutfit)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}