package com.example.a0178_wardrobee.ui.outfit

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.data.model.Clothes
import com.example.a0178_wardrobee.data.model.OutfitTheme
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.DropdownField
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorBanner
import com.example.a0178_wardrobee.ui.components.FormTextField
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.PrimaryButton
import com.example.a0178_wardrobee.ui.components.SectionTitle
import com.example.a0178_wardrobee.ui.components.WhiteCard
import com.example.a0178_wardrobee.ui.theme.Blue100
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.ErrorRed
import com.example.a0178_wardrobee.ui.theme.Ink
import com.example.a0178_wardrobee.ui.theme.TextDark
import com.example.a0178_wardrobee.ui.theme.TextGray
import com.example.a0178_wardrobee.util.Validation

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
        topBar = {
            AppTopBar(
                title = if (isEdit) "Edit Outfit" else "Add Outfit",
                subtitle = "Mix and match your clothes",
                onBack = onBack
            )
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))

            // Outfit butuh pakaian, jadi pengguna diminta menambah pakaian dulu
            state.allClothes.isEmpty() && state.errorMessage == null -> EmptyState(
                icon = Icons.AutoMirrored.Filled.List,
                title = "No clothes yet",
                message = "Please add clothes first from the Clothes menu",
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
                // ----- Data outfit -----
                WhiteCard {
                    Column(verticalArrangement = Arrangement.spacedBy(Dimens.FieldSpacing)) {
                        SectionTitle("Outfit Details")
                        FormTextField(
                            value = state.nama,
                            onValueChange = viewModel::onNamaChange,
                            label = "Outfit name",
                            placeholder = "e.g. Monday Class",
                            error = state.namaError,
                            capitalization = KeyboardCapitalization.Words,
                            maxLength = Validation.NAME_MAX,
                            enabled = !state.isSaving
                        )
                        DropdownField(
                            label = "Theme",
                            options = OutfitTheme.all,
                            selected = state.tema,
                            optionLabel = { it },
                            onSelect = viewModel::onTemaChange,
                            error = state.temaError,
                            enabled = !state.isSaving
                        )
                        FormTextField(
                            value = state.catatan,
                            onValueChange = viewModel::onCatatanChange,
                            label = "Notes",
                            placeholder = "e.g. Wear a watch",
                            error = state.catatanError,
                            singleLine = false,
                            optional = true,
                            capitalization = KeyboardCapitalization.Sentences,
                            maxLength = Validation.NOTES_MAX,
                            enabled = !state.isSaving
                        )
                    }
                }

                // ----- Pilihan pakaian, dikelompokkan per kategori -----
                WhiteCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionTitle("Select Clothes", modifier = Modifier.weight(1f))
                        Chip(text = "${state.selectedClothesIds.size} selected")
                    }
                    state.clothesError?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRed,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    val groups = state.allClothes.groupBy { it.categories?.nama ?: "Other" }
                    groups.forEach { (categoryName, clothesList) ->
                        Text(
                            text = categoryName,
                            style = MaterialTheme.typography.titleSmall,
                            color = TextGray,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            clothesList.forEach { clothes ->
                                val id = clothes.id ?: return@forEach
                                ClothesOption(
                                    clothes = clothes,
                                    selected = id in state.selectedClothesIds,
                                    enabled = !state.isSaving,
                                    onToggle = { viewModel.toggleClothes(id) }
                                )
                            }
                        }
                    }
                }

                // Pesan dari server, contoh: gagal menyimpan
                state.errorMessage?.let { ErrorBanner(message = it) }

                PrimaryButton(
                    text = if (isEdit) "Save Changes" else "Add Outfit",
                    onClick = viewModel::save,
                    isLoading = state.isSaving,
                    enabled = state.allClothes.isNotEmpty()
                )
            }
        }
    }
}

// Satu pilihan pakaian yang bisa dicentang.
// Latar biru muda dan garis biru kalau sedang dipilih, putih dengan garis gelap kalau tidak.
@Composable
private fun ClothesOption(
    clothes: Clothes,
    selected: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(Dimens.FieldShape)
            .background(if (selected) Blue100 else Color.White)
            .border(Dimens.BorderWidth, if (selected) Blue600 else Ink, Dimens.FieldShape)
            .clickable(enabled = enabled, onClick = onToggle)
            .padding(end = 12.dp)
    ) {
        Checkbox(
            checked = selected,
            onCheckedChange = { onToggle() },
            enabled = enabled,
            colors = CheckboxDefaults.colors(
                checkedColor = Blue600,
                uncheckedColor = Ink,
                checkmarkColor = Color.White
            )
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = clothes.nama,
                style = MaterialTheme.typography.titleSmall,
                color = TextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${clothes.warna} • Size ${clothes.ukuran}",
                style = MaterialTheme.typography.bodySmall,
                color = TextGray
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
    }
}