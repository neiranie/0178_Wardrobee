package com.example.a0178_wardrobee.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.a0178_wardrobee.data.model.Schedule
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.ConfirmDialog
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorState
import com.example.a0178_wardrobee.ui.components.ItemCard
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.ShowMessage
import com.example.a0178_wardrobee.util.Formatters

// Layar daftar jadwal outfit (menu bawah: Schedule).
// Ada tombol untuk menyimpan jadwal ke file dan membuka file tersebut.
@Composable
fun ScheduleScreen(
    onAdd: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenFile: () -> Unit,
    viewModel: ScheduleViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.uiState
    var deleting by remember { mutableStateOf<Schedule?>(null) }
    val today = Formatters.today()

    LaunchedEffect(Unit) { viewModel.loadSchedules() }
    ShowMessage(viewModel.message, viewModel::clearMessage)

    Scaffold(
        topBar = { AppTopBar(title = "Schedule") },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Filled.Add, contentDescription = "Add Schedule")
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            // Tombol simpan ke file dan buka file
            Row(modifier = Modifier.padding(horizontal = 16.dp)) {
                OutlinedButton(
                    onClick = viewModel::saveToFile,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) { Text("Save to File") }
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedButton(
                    onClick = onOpenFile,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                ) { Text("Open File") }
            }

            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(state.errorMessage, viewModel::loadSchedules)
                state.items.isEmpty() -> EmptyState("No schedules yet")
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.items, key = { it.id ?: 0L }) { schedule ->
                        ItemCard(
                            title = schedule.acara,
                            subtitle = Formatters.displayDate(schedule.tanggal),
                            onEdit = { schedule.id?.let(onEdit) },
                            onDelete = { deleting = schedule },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Row {
                                Chip(text = schedule.outfits?.nama ?: "-")
                                // Tanda untuk jadwal hari ini
                                if (schedule.tanggal == today) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Chip(
                                        text = "Today",
                                        background = MaterialTheme.colorScheme.primary,
                                        textColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                }
                            }
                            val clothes = schedule.outfits?.clothesNames.orEmpty()
                            if (clothes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = clothes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!schedule.catatan.isNullOrBlank()) {
                                Text(
                                    text = schedule.catatan,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    deleting?.let { schedule ->
        ConfirmDialog(
            title = "Delete Schedule",
            message = "Delete schedule \"${schedule.acara}\"?",
            onConfirm = {
                schedule.id?.let(viewModel::deleteSchedule)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}