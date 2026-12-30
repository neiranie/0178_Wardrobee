package com.example.a0178_wardrobee.ui.schedule

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.data.model.Schedule
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AddFab
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.ConfirmDialog
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorState
import com.example.a0178_wardrobee.ui.components.ItemCard
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.PrimaryButton
import com.example.a0178_wardrobee.ui.components.SearchField
import com.example.a0178_wardrobee.ui.components.SecondaryButton
import com.example.a0178_wardrobee.ui.components.ShowMessage
import com.example.a0178_wardrobee.ui.theme.Blue100
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.BlueSoft
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.Ink
import com.example.a0178_wardrobee.ui.theme.TextDark
import com.example.a0178_wardrobee.ui.theme.TextGray
import com.example.a0178_wardrobee.util.Formatters

// Layar daftar jadwal outfit (menu bawah: Schedule).
// Ada kolom pencarian (acara atau nama outfit), serta tombol untuk menyimpan jadwal ke file dan membacanya lagi.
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
        topBar = { AppTopBar(title = "Schedule", subtitle = "Plan what to wear") },
        floatingActionButton = { AddFab(onClick = onAdd, contentDescription = "Add Schedule") }
    ) { padding ->
        // Daftar yang tampil (sudah disaring sesuai kata kunci)
        val shown = viewModel.filteredItems

        Column(modifier = Modifier.padding(padding)) {
            // Tombol simpan ke file dan baca file
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
                modifier = Modifier.padding(
                    start = Dimens.ScreenPadding,
                    end = Dimens.ScreenPadding,
                    top = Dimens.ScreenPadding
                )
            ) {
                PrimaryButton(
                    text = "Save to File",
                    onClick = viewModel::saveToFile,
                    enabled = state.items.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                )
                SecondaryButton(
                    text = "Read from File",
                    onClick = onOpenFile,
                    modifier = Modifier.weight(1f)
                )
            }

            // Kolom pencarian berdasarkan acara atau nama outfit
            SearchField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = "Search event or outfit",
                modifier = Modifier.padding(
                    start = Dimens.ScreenPadding,
                    end = Dimens.ScreenPadding,
                    top = Dimens.ItemSpacing
                )
            )

            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(state.errorMessage, viewModel::loadSchedules)
                state.items.isEmpty() -> EmptyState(
                    icon = Icons.Filled.DateRange,
                    title = "No schedules yet",
                    message = "Tap + to plan an outfit for a date"
                )
                // Ada jadwal, tetapi tidak ada yang cocok dengan kata kunci
                shown.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Search,
                    title = "No results found",
                    message = "Try another event or outfit name"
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
                    items(shown, key = { it.id ?: 0L }) { schedule ->
                        val isPast = schedule.tanggal < today
                        ItemCard(
                            title = schedule.acara,
                            subtitle = Formatters.displayDate(schedule.tanggal),
                            leading = { DateBadge(date = schedule.tanggal, isPast = isPast) },
                            onEdit = { schedule.id?.let(onEdit) },
                            onDelete = { deleting = schedule }
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Chip(text = schedule.outfits?.nama ?: "-")
                                // Tanda status jadwal: hari ini, besok, atau sudah lewat
                                when {
                                    schedule.tanggal == today -> Chip(
                                        text = "Today",
                                        background = Blue600,
                                        textColor = Color.White
                                    )
                                    schedule.tanggal == Formatters.tomorrow() -> Chip(text = "Tomorrow")
                                    isPast -> Chip(text = "Past", background = BlueSoft, textColor = TextGray)
                                }
                            }
                            val clothes = schedule.outfits?.clothesNames.orEmpty()
                            if (clothes.isNotBlank()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = clothes,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextGray,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (!schedule.catatan.isNullOrBlank()) {
                                Text(
                                    text = schedule.catatan,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextGray,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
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
            message = "Delete schedule \"${schedule.acara}\" on ${Formatters.displayDate(schedule.tanggal)}?",
            onConfirm = {
                schedule.id?.let(viewModel::deleteSchedule)
                deleting = null
            },
            onDismiss = { deleting = null }
        )
    }
}

// Kotak tanggal di kiri kartu jadwal, contoh: 30 / DEC.
// Biru muda untuk jadwal yang akan datang, biru sangat pucat kalau tanggal sudah lewat.
@Composable
private fun DateBadge(date: String, isPast: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .size(Dimens.IconBoxSize + 6.dp)
            .background(if (isPast) BlueSoft else Blue100, Dimens.IconBoxShape)
            .border(Dimens.BorderWidth, Ink, Dimens.IconBoxShape)
    ) {
        Text(
            text = Formatters.dayOfMonth(date),
            style = MaterialTheme.typography.titleMedium,
            color = if (isPast) TextGray else TextDark
        )
        Text(
            text = Formatters.monthShort(date),
            style = MaterialTheme.typography.labelSmall,
            color = if (isPast) TextGray else Blue600
        )
    }
}