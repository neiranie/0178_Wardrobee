package com.example.a0178_wardrobee.ui.outfit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.example.a0178_wardrobee.data.model.Outfit
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.ConfirmDialog
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorState
import com.example.a0178_wardrobee.ui.components.ItemCard
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.ShowMessage

// Layar daftar outfit (menu bawah: Outfits)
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
        topBar = { AppTopBar(title = "Outfits") },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = "Add Outfit")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            state.errorMessage != null -> ErrorState(
                message = state.errorMessage,
                onRetry = viewModel::loadOutfits,
                modifier = Modifier.padding(padding)
            )
            state.items.isEmpty() -> EmptyState("No outfits yet", Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.items, key = { it.id ?: 0L }) { outfit ->
                    // Daftar nama pakaian di dalam outfit
                    val clothesNames = outfit.outfitItems.orEmpty()
                        .mapNotNull { it.clothes?.nama }
                        .joinToString(", ")

                    ItemCard(
                        title = outfit.nama,
                        subtitle = clothesNames.ifBlank { "No clothes" },
                        onEdit = { outfit.id?.let(onEdit) },
                        onDelete = { deleting = outfit }
                    ) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Chip(text = outfit.tema)
                        if (!outfit.catatan.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = outfit.catatan,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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
            message = "Delete \"${outfit.nama}\"?",
            onConfirm = {
                outfit.id?.let(viewModel::deleteOutfit)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}