package com.example.a0178_wardrobee.ui.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.data.model.Category
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AddFab
import com.example.a0178_wardrobee.ui.components.AppDialog
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.ConfirmDialog
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorState
import com.example.a0178_wardrobee.ui.components.FormTextField
import com.example.a0178_wardrobee.ui.components.IconBox
import com.example.a0178_wardrobee.ui.components.ItemCard
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.SearchField
import com.example.a0178_wardrobee.ui.components.ShowMessage
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.util.Validation

// Layar daftar kategori dengan kolom pencarian. Tambah dan ubah memakai dialog, hapus memakai konfirmasi.
@Composable
fun CategoryScreen(
    onBack: () -> Unit,
    viewModel: CategoryViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.uiState

    // showForm = dialog tambah/ubah terbuka, editing = kategori yang sedang diubah (null = tambah)
    var showForm by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Category?>(null) }
    // deleting = kategori yang akan dihapus (dialog konfirmasi tampil jika tidak null)
    var deleting by remember { mutableStateOf<Category?>(null) }

    // Muat data setiap kali layar dibuka
    LaunchedEffect(Unit) { viewModel.loadCategories() }
    ShowMessage(viewModel.message, viewModel::clearMessage)

    Scaffold(
        topBar = { AppTopBar(title = "Categories", subtitle = "Group your clothes", onBack = onBack) },
        floatingActionButton = {
            AddFab(
                onClick = {
                    editing = null
                    viewModel.clearFormError()
                    showForm = true
                },
                contentDescription = "Add Category"
            )
        }
    ) { padding ->
        // Daftar yang tampil (sudah disaring sesuai kata kunci)
        val shown = viewModel.filteredItems

        Column(modifier = Modifier.padding(padding)) {
            // Kolom pencarian berdasarkan nama kategori
            SearchField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = "Search categories",
                modifier = Modifier.padding(
                    start = Dimens.ScreenPadding,
                    end = Dimens.ScreenPadding,
                    top = Dimens.ScreenPadding
                )
            )

            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(state.errorMessage, viewModel::loadCategories)
                // Pesan berbeda: belum ada kategori sama sekali, atau hasil pencarian kosong
                state.items.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Menu,
                    title = "No categories yet",
                    message = "Tap + to add your first category, for example Tops or Shoes"
                )
                shown.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Search,
                    title = "No results found",
                    message = "Try another category name"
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
                    items(shown, key = { it.id ?: 0L }) { category ->
                        ItemCard(
                            title = category.nama,
                            subtitle = "",
                            leading = { IconBox(icon = Icons.Filled.Menu) },
                            onEdit = {
                                editing = category
                                viewModel.clearFormError()
                                showForm = true
                            },
                            onDelete = { deleting = category }
                        )
                    }
                }
            }
        }
    }

    // Dialog tambah atau ubah kategori
    if (showForm) {
        CategoryFormDialog(
            initialName = editing?.nama ?: "",
            isEdit = editing != null,
            isSaving = viewModel.isSaving,
            serverError = viewModel.formError,
            otherNames = viewModel.otherNames(editing?.id),
            onNameChange = viewModel::clearFormError,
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
            message = "Delete \"${category.nama}\"? Categories that are still used by clothes cannot be deleted.",
            onConfirm = {
                category.id?.let(viewModel::deleteCategory)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

// Dialog berisi satu kolom nama kategori, dipakai untuk tambah dan ubah.
// Nama dicek dulu di HP (wajib, 2-30 karakter, tidak kembar) sebelum dikirim ke server.
@Composable
private fun CategoryFormDialog(
    initialName: String,
    isEdit: Boolean,
    isSaving: Boolean,
    serverError: String?,
    otherNames: List<String>,
    onNameChange: () -> Unit,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    // Isi kolom nama, awalnya diisi nama lama saat mode ubah
    var nama by remember { mutableStateOf(initialName) }
    // Pesan error dari pengecekan di HP
    var localError by remember { mutableStateOf<String?>(null) }

    AppDialog(
        title = if (isEdit) "Edit Category" else "Add Category",
        icon = if (isEdit) Icons.Filled.Edit else Icons.Filled.Menu,
        confirmText = "Save",
        isLoading = isSaving,
        onConfirm = {
            localError = Validation.validateCategoryName(nama, otherNames)
            if (localError == null) onSave(nama)
        },
        onDismiss = onDismiss
    ) {
        FormTextField(
            value = nama,
            onValueChange = {
                nama = it
                localError = null
                onNameChange()
            },
            label = "Category name",
            placeholder = "e.g. Tops",
            error = localError ?: serverError,
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Done,
            maxLength = Validation.CATEGORY_MAX,
            enabled = !isSaving
        )
    }
}