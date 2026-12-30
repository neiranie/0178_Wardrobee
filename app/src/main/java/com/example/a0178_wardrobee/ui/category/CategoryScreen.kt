package com.example.a0178_wardrobee.ui.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.data.model.Category
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.ConfirmDialog
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorState
import com.example.a0178_wardrobee.ui.components.FormTextField
import com.example.a0178_wardrobee.ui.components.ItemCard
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.ShowMessage

// Layar daftar kategori. Tambah dan ubah memakai dialog, hapus memakai konfirmasi.
@Composable
fun CategoryScreen(
    onBack: () -> Unit,
    viewModel: CategoryViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.uiState

    // showForm = dialog tambah/ubah terbuka, editing = kategori yang sedang diubah (null = tambah)
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Category?>(null) }
    var deleting by remember { mutableStateOf<Category?>(null) }

    // Muat data setiap kali layar dibuka
    LaunchedEffect(Unit) { viewModel.loadCategories() }
    ShowMessage(viewModel.message, viewModel::clearMessage)

    Scaffold(
        topBar = { AppTopBar(title = "Categories", onBack = onBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editing = null
                showForm = true
            }) {
                Icon(Icons.Filled.Add, contentDescription = "Add Category")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            state.errorMessage != null -> ErrorState(
                message = state.errorMessage,
                onRetry = viewModel::loadCategories,
                modifier = Modifier.padding(padding)
            )
            state.items.isEmpty() -> EmptyState("No categories yet", Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.items, key = { it.id ?: 0L }) { category ->
                    ItemCard(
                        title = category.nama,
                        subtitle = "",
                        onEdit = {
                            editing = category
                            showForm = true
                        },
                        onDelete = { deleting = category }
                    )
                }
            }
        }
    }

    // Dialog tambah atau ubah kategori
    if (showForm) {
        CategoryFormDialog(
            initialName = editing?.nama ?: "",
            isEdit = editing != null,
            onSave = { nama ->
                viewModel.saveCategory(editing?.id, nama) { showForm = false }
            },
            onDismiss = { showForm = false }
        )
    }

    // Dialog konfirmasi hapus
    deleting?.let { category ->
        ConfirmDialog(
            title = "Delete Category",
            message = "Delete \"${category.nama}\"?",
            onConfirm = {
                category.id?.let(viewModel::deleteCategory)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

@Composable
private fun CategoryFormDialog(
    initialName: String,
    isEdit: Boolean,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var nama by remember { mutableStateOf(initialName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isEdit) "Edit Category" else "Add Category") },
        text = {
            FormTextField(
                value = nama,
                onValueChange = { nama = it },
                label = "Category name",
                error = null
            )
        },
        confirmButton = { TextButton(onClick = { onSave(nama) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}