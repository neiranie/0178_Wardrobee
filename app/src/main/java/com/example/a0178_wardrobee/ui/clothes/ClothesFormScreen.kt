package com.example.a0178_wardrobee.ui.clothes

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.DropdownField
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorBanner
import com.example.a0178_wardrobee.ui.components.FormTextField
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.PrimaryButton
import com.example.a0178_wardrobee.ui.components.SectionTitle
import com.example.a0178_wardrobee.ui.components.WhiteCard
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.util.Validation

// Form tambah dan ubah pakaian (nama, warna, ukuran, kategori)
@Composable
fun ClothesFormScreen(
    clothesId: Long?,
    onBack: () -> Unit,
    viewModel: ClothesFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.state
    val context = LocalContext.current
    val isEdit = clothesId != null

    LaunchedEffect(clothesId) { viewModel.load(clothesId) }

    // Setelah tersimpan, tampilkan pesan lalu kembali ke daftar
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            Toast.makeText(context, if (isEdit) "Clothes updated" else "Clothes added", Toast.LENGTH_SHORT).show()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEdit) "Edit Clothes" else "Add Clothes",
                subtitle = "Fill in the clothes details",
                onBack = onBack
            )
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))

            // Kalau belum ada kategori, pengguna diminta membuat kategori dulu
            state.categories.isEmpty() && state.errorMessage == null -> EmptyState(
                icon = Icons.Filled.Menu,
                title = "No categories yet",
                message = "Please add a category first from Profile > Categories",
                modifier = Modifier.padding(padding)
            )

            else -> Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(Dimens.ScreenPadding)
            ) {
                WhiteCard {
                    Column(verticalArrangement = Arrangement.spacedBy(Dimens.FieldSpacing)) {
                        SectionTitle("Clothes Details")
                        FormTextField(
                            value = state.nama,
                            onValueChange = viewModel::onNamaChange,
                            label = "Name",
                            placeholder = "e.g. White Shirt",
                            error = state.namaError,
                            capitalization = KeyboardCapitalization.Words,
                            maxLength = Validation.NAME_MAX,
                            enabled = !state.isSaving
                        )
                        FormTextField(
                            value = state.warna,
                            onValueChange = viewModel::onWarnaChange,
                            label = "Color",
                            placeholder = "e.g. Navy",
                            error = state.warnaError,
                            capitalization = KeyboardCapitalization.Words,
                            maxLength = Validation.COLOR_MAX,
                            enabled = !state.isSaving
                        )
                        FormTextField(
                            value = state.ukuran,
                            onValueChange = viewModel::onUkuranChange,
                            label = "Size",
                            placeholder = "e.g. M, XL, 30",
                            error = state.ukuranError,
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Done,
                            maxLength = Validation.SIZE_MAX,
                            enabled = !state.isSaving
                        )
                        DropdownField(
                            label = "Category",
                            options = state.categories,
                            selected = state.categories.find { it.id == state.categoryId },
                            optionLabel = { it.nama },
                            onSelect = viewModel::onCategoryChange,
                            error = state.categoryError,
                            enabled = !state.isSaving
                        )
                    }
                }

                // Pesan dari server, contoh: gagal menyimpan
                state.errorMessage?.let { ErrorBanner(message = it) }

                PrimaryButton(
                    text = if (isEdit) "Save Changes" else "Add Clothes",
                    onClick = viewModel::save,
                    isLoading = state.isSaving,
                    enabled = state.categories.isNotEmpty()
                )
            }
        }
    }
}