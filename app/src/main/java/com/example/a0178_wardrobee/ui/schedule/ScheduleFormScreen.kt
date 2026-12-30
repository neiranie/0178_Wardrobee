package com.example.a0178_wardrobee.ui.schedule

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.DropdownField
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorBanner
import com.example.a0178_wardrobee.ui.components.FormTextField
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.PickerField
import com.example.a0178_wardrobee.ui.components.PrimaryButton
import com.example.a0178_wardrobee.ui.components.SectionTitle
import com.example.a0178_wardrobee.ui.components.WhiteCard
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.Blue700
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.Ink
import com.example.a0178_wardrobee.ui.theme.TextGray
import com.example.a0178_wardrobee.util.Formatters
import com.example.a0178_wardrobee.util.Validation

// Form tambah dan ubah jadwal (tanggal, acara, outfit, catatan)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleFormScreen(
    scheduleId: Long?,
    onBack: () -> Unit,
    viewModel: ScheduleFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.state
    val context = LocalContext.current
    val isEdit = scheduleId != null
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(scheduleId) { viewModel.load(scheduleId) }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            Toast.makeText(context, if (isEdit) "Schedule updated" else "Schedule added", Toast.LENGTH_SHORT).show()
            onBack()
        }
    }

    Scaffold(
        topBar = {
            AppTopBar(
                title = if (isEdit) "Edit Schedule" else "Add Schedule",
                subtitle = "Plan what to wear",
                onBack = onBack
            )
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))

            // Jadwal butuh outfit, jadi pengguna diminta membuat outfit dulu
            state.outfits.isEmpty() && state.errorMessage == null -> EmptyState(
                icon = Icons.Filled.Favorite,
                title = "No outfits yet",
                message = "Please create an outfit first from the Outfits menu",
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
                        SectionTitle("Schedule Details")

                        // Kolom tanggal: diklik untuk membuka kalender
                        Column {
                            PickerField(
                                label = "Date",
                                value = if (state.tanggal.isBlank()) "" else Formatters.displayDate(state.tanggal),
                                placeholder = "Select a date",
                                trailingIcon = Icons.Filled.DateRange,
                                error = state.tanggalError,
                                onClick = { showDatePicker = true },
                                enabled = !state.isSaving
                            )
                            // Pilihan cepat: hari ini dan besok
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(top = 8.dp)
                            ) {
                                QuickDateChip(
                                    text = "Today",
                                    selected = state.tanggal == Formatters.today(),
                                    enabled = !state.isSaving,
                                    onClick = { viewModel.onTanggalChange(Formatters.today()) }
                                )
                                QuickDateChip(
                                    text = "Tomorrow",
                                    selected = state.tanggal == Formatters.tomorrow(),
                                    enabled = !state.isSaving,
                                    onClick = { viewModel.onTanggalChange(Formatters.tomorrow()) }
                                )
                            }
                        }

                        FormTextField(
                            value = state.acara,
                            onValueChange = viewModel::onAcaraChange,
                            label = "Event",
                            placeholder = "e.g. Campus, Wedding",
                            error = state.acaraError,
                            capitalization = KeyboardCapitalization.Words,
                            maxLength = Validation.EVENT_MAX,
                            enabled = !state.isSaving
                        )
                        DropdownField(
                            label = "Outfit",
                            options = state.outfits,
                            selected = state.outfits.find { it.id == state.outfitId },
                            optionLabel = { "${it.nama} (${it.tema})" },
                            onSelect = viewModel::onOutfitChange,
                            error = state.outfitError,
                            enabled = !state.isSaving
                        )
                        FormTextField(
                            value = state.catatan,
                            onValueChange = viewModel::onCatatanChange,
                            label = "Notes",
                            placeholder = "e.g. At 7 PM",
                            error = state.catatanError,
                            singleLine = false,
                            optional = true,
                            capitalization = KeyboardCapitalization.Sentences,
                            maxLength = Validation.NOTES_MAX,
                            enabled = !state.isSaving
                        )
                    }
                }

                // Pesan dari server, contoh: gagal menyimpan
                state.errorMessage?.let { ErrorBanner(message = it) }

                PrimaryButton(
                    text = if (isEdit) "Save Changes" else "Add Schedule",
                    onClick = viewModel::save,
                    isLoading = state.isSaving,
                    enabled = state.outfits.isNotEmpty()
                )
            }
        }
    }

    // Kalender untuk memilih tanggal
    if (showDatePicker) {
        // Batas pilihan tanggal: hari ini (termasuk besok dan seterusnya) sampai 31 Desember tahun depan.
        // Saat mengubah jadwal lama, tanggal lamanya tetap boleh dipilih walaupun sudah lewat.
        val today = Formatters.today()
        val maxDate = Formatters.maxScheduleDate()
        val original = state.originalTanggal
        // Tahun yang tampil di kalender: tahun ini dan tahun depan
        // (ditambah tahun jadwal lama kalau jadwal lama dari tahun sebelumnya)
        val minYear = minOf(Formatters.currentYear(), original?.take(4)?.toIntOrNull() ?: Int.MAX_VALUE)
        val maxYear = Formatters.maxScheduleYear()

        val selectableDates = remember(today, maxDate, original) {
            object : SelectableDates {
                // Kalender memberi tanggal dalam milidetik (UTC), diubah dulu ke yyyy-MM-dd
                // lalu dibandingkan sebagai teks, contoh: "2026-12-31" >= "2026-12-30".
                // Tanggal yang sudah lewat dan setelah batas akhir tidak bisa diklik.
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val date = Formatters.millisToDbDate(utcTimeMillis)
                    return (date >= today && date <= maxDate) || date == original
                }

                // Tahun di luar rentang tidak bisa dipilih di daftar tahun
                override fun isSelectableYear(year: Int): Boolean = year in minYear..maxYear
            }
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.dbDateToMillis(state.tanggal),
            // Bulan yang pertama tampil: bulan tanggal terpilih, atau bulan ini kalau belum memilih
            initialDisplayedMonthMillis = Formatters.dbDateToMillis(state.tanggal.ifBlank { today }),
            yearRange = minYear..maxYear,
            selectableDates = selectableDates
        )
        val pickerColors = DatePickerDefaults.colors(
            containerColor = Color.White,
            selectedDayContainerColor = Blue600,
            selectedDayContentColor = Color.White,
            todayContentColor = Blue600,
            todayDateBorderColor = Blue600,
            selectedYearContainerColor = Blue600,
            selectedYearContentColor = Color.White
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    enabled = datePickerState.selectedDateMillis != null,
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            viewModel.onTanggalChange(Formatters.millisToDbDate(it))
                        }
                        showDatePicker = false
                    }
                ) { Text("OK", style = MaterialTheme.typography.labelLarge) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", style = MaterialTheme.typography.labelLarge, color = TextGray)
                }
            },
            colors = pickerColors
        ) {
            DatePicker(state = datePickerState, colors = pickerColors)
        }
    }
}

// Tombol kecil berbentuk kapsul untuk memilih tanggal dengan cepat.
// Yang terpilih berwarna biru penuh, yang lain putih. Keduanya bergaris tepi gelap.
@Composable
private fun QuickDateChip(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = if (selected) Color.White else Blue700,
        modifier = Modifier
            .clip(Dimens.PillShape)
            .background(if (selected) Blue600 else Color.White)
            .border(1.5.dp, Ink, Dimens.PillShape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}