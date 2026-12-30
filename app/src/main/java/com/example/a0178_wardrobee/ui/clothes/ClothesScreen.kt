package com.example.a0178_wardrobee.ui.clothes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.ConfirmDialog
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorState
import com.example.a0178_wardrobee.ui.components.ItemCard
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.ShowMessage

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
        topBar = { AppTopBar(title = "Clothes") },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = "Add Clothes")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Kolom pencarian berdasarkan nama pakaian
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = { Text("Search clothes") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(state.errorMessage, viewModel::loadClothes)
                // Pesan berbeda: belum ada pakaian sama sekali, atau hasil pencarian kosong
                state.items.isEmpty() && viewModel.searchQuery.isBlank() -> EmptyState("No clothes yet")
                state.items.isEmpty() -> EmptyState("No results found")
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.items, key = { it.id ?: 0L }) { clothes ->
                        ItemCard(
                            title = clothes.nama,
                            subtitle = "Color: ${clothes.warna} • Size: ${clothes.ukuran}",
                            onEdit = { clothes.id?.let(onEdit) },
                            onDelete = { deleting = clothes }
                        ) {
                            Spacer(modifier = Modifier.height(6.dp))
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
            message = "Delete \"${clothes.nama}\"?",
            onConfirm = {
                clothes.id?.let(viewModel::deleteClothes)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}