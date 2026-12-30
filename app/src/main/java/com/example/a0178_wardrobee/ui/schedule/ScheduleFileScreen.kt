package com.example.a0178_wardrobee.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.IconBox
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.WhiteCard
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.TextDark
import com.example.a0178_wardrobee.ui.theme.TextGray
import com.example.a0178_wardrobee.util.Formatters

// Layar untuk membaca isi file jadwal yang sudah disimpan di HP.
// Setiap baris file (tanggal | acara | outfit | pakaian) ditampilkan sebagai kartu.
@Composable
fun ScheduleFileScreen(
    onBack: () -> Unit,
    viewModel: ScheduleFileViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.state

    LaunchedEffect(Unit) { viewModel.loadFile() }

    Scaffold(
        topBar = { AppTopBar(title = "Schedule File", subtitle = "Saved on this device", onBack = onBack) }
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            // Contoh pesan: "Schedule file not found"
            state.errorMessage != null -> EmptyState(
                icon = Icons.Filled.Info,
                title = state.errorMessage,
                message = "Tap \"Save to File\" on the Schedule page first",
                modifier = Modifier.padding(padding)
            )
            state.lines.isEmpty() -> EmptyState(
                icon = Icons.Filled.Info,
                title = "File is empty",
                message = "Save your schedules to the file again",
                modifier = Modifier.padding(padding)
            )
            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(Dimens.ScreenPadding),
                verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing)
            ) {
                item {
                    Text(
                        text = "${state.lines.size} schedules in file",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextGray
                    )
                }
                items(state.lines) { line ->
                    FileLineCard(line = line)
                }
            }
        }
    }
}

// Kartu untuk satu baris file. Baris dipecah berdasarkan tanda " | ".
// Kalau formatnya tidak sesuai, baris ditampilkan apa adanya.
@Composable
private fun FileLineCard(line: String) {
    val parts = line.split(" | ")
    WhiteCard {
        if (parts.size < 4) {
            Text(text = line, style = MaterialTheme.typography.bodyMedium, color = TextDark)
            return@WhiteCard
        }
        val (tanggal, acara, outfit, clothes) = parts
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(icon = Icons.Filled.DateRange)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = acara, style = MaterialTheme.typography.titleMedium, color = TextDark)
                Text(
                    text = Formatters.displayDate(tanggal),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGray
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Chip(text = outfit)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = clothes, style = MaterialTheme.typography.bodySmall, color = TextGray)
    }
}