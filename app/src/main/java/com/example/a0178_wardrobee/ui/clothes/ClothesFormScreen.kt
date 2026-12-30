package com.example.a0178_wardrobee.ui.clothes

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.DropdownField
import com.example.a0178_wardrobee.ui.components.FormTextField
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.WhiteCard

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
        topBar = { AppTopBar(title = if (isEdit) "Edit Clothes" else "Add Clothes", onBack = onBack) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (state.isLoading) {
            LoadingState(Modifier.padding(padding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(16.dp)
        ) {
            WhiteCard {
                FormTextField(state.nama, viewModel::onNamaChange, "Name", state.namaError)
                FormTextField(state.warna, viewModel::onWarnaChange, "Color", state.warnaError)
                FormTextField(state.ukuran, viewModel::onUkuranChange, "Size", state.ukuranError)

                // Kalau belum ada kategori, pengguna diminta membuat kategori dulu
                if (state.categories.isEmpty()) {
                    Text(
                        text = "No categories yet. Please add a category first from Profile > Categories.",
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    DropdownField(
                        label = "Category",
                        options = state.categories,
                        selected = state.categories.find { it.id == state.categoryId },
                        optionLabel = { it.nama },
                        onSelect = viewModel::onCategoryChange,
                        error = state.categoryError
                    )
                }

                state.errorMessage?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = viewModel::save,
                    enabled = !state.isSaving && state.categories.isNotEmpty(),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(if (state.isSaving) "Saving..." else "Save")
                }
            }
        }
    }
}