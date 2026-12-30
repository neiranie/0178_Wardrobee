package com.example.a0178_wardrobee.ui.outfit

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.data.model.OutfitTheme
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.DropdownField
import com.example.a0178_wardrobee.ui.components.FormTextField
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.WhiteCard

// Form tambah dan ubah outfit (nama, tema, catatan, pilihan pakaian)
@Composable
fun OutfitFormScreen(
    outfitId: Long?,
    onBack: () -> Unit,
    viewModel: OutfitFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.state
    val context = LocalContext.current
    val isEdit = outfitId != null

    LaunchedEffect(outfitId) { viewModel.load(outfitId) }

    // Setelah tersimpan, tampilkan pesan lalu kembali ke daftar
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            Toast.makeText(context, if (isEdit) "Outfit updated" else "Outfit added", Toast.LENGTH_SHORT).show()
            onBack()
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = if (isEdit) "Edit Outfit" else "Add Outfit", onBack = onBack) },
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
                FormTextField(state.nama, viewModel::onNamaChange, "Outfit name", state.namaError)
                DropdownField(
                    label = "Theme",
                    options = OutfitTheme.all,
                    selected = state.tema,
                    optionLabel = { it },
                    onSelect = viewModel::onTemaChange,
                    error = state.temaError
                )
                FormTextField(
                    value = state.catatan,
                    onValueChange = viewModel::onCatatanChange,
                    label = "Notes (optional)",
                    error = null,
                    singleLine = false
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Daftar pakaian yang bisa dicentang
            WhiteCard {
                Text(text = "Select Clothes", fontWeight = FontWeight.SemiBold)
                state.clothesError?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                if (state.allClothes.isEmpty()) {
                    Text(
                        text = "No clothes yet. Please add clothes first.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                state.allClothes.forEach { clothes ->
                    val id = clothes.id ?: return@forEach
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.toggleClothes(id) }
                    ) {
                        Checkbox(
                            checked = id in state.selectedClothesIds,
                            onCheckedChange = { viewModel.toggleClothes(id) }
                        )
                        Column {
                            Text(text = clothes.nama)
                            Text(
                                text = "${clothes.categories?.nama ?: "-"} • ${clothes.warna} • ${clothes.ukuran}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            state.errorMessage?.let {
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = it, color = MaterialTheme.colorScheme.error)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = viewModel::save,
                enabled = !state.isSaving,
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