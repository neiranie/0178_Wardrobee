package com.example.a0178_wardrobee.ui.schedule

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.a0178_wardrobee.util.Formatters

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
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(scheduleId) { viewModel.load(scheduleId) }

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            Toast.makeText(context, if (isEdit) "Schedule updated" else "Schedule added", Toast.LENGTH_SHORT).show()
            onBack()
        }
    }

    Scaffold(
        topBar = { AppTopBar(title = if (isEdit) "Edit Schedule" else "Add Schedule", onBack = onBack) },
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
                // Kolom tanggal: diklik untuk membuka kalender
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = if (state.tanggal.isBlank()) "" else Formatters.displayDate(state.tanggal),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Date") },
                        trailingIcon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
                        isError = state.tanggalError != null,
                        supportingText = { state.tanggalError?.let { Text(it) } },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clickable { showDatePicker = true }
                    )
                }

                FormTextField(state.acara, viewModel::onAcaraChange, "Event", state.acaraError)

                if (state.outfits.isEmpty()) {
                    Text(
                        text = "No outfits yet. Please add an outfit first.",
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    DropdownField(
                        label = "Outfit",
                        options = state.outfits,
                        selected = state.outfits.find { it.id == state.outfitId },
                        optionLabel = { "${it.nama} (${it.tema})" },
                        onSelect = viewModel::onOutfitChange,
                        error = state.outfitError
                    )
                }

                FormTextField(
                    value = state.catatan,
                    onValueChange = viewModel::onCatatanChange,
                    label = "Notes (optional)",
                    error = null,
                    singleLine = false
                )

                state.errorMessage?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = viewModel::save,
                    enabled = !state.isSaving && state.outfits.isNotEmpty(),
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

    // Kalender untuk memilih tanggal
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.dbDateToMillis(state.tanggal)
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        viewModel.onTanggalChange(Formatters.millisToDbDate(it))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}