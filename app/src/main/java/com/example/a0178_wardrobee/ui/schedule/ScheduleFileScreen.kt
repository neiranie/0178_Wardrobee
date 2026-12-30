package com.example.a0178_wardrobee.ui.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.WhiteCard

// Layar untuk membaca isi file jadwal yang sudah disimpan di HP
@Composable
fun ScheduleFileScreen(
    onBack: () -> Unit,
    viewModel: ScheduleFileViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.state

    LaunchedEffect(Unit) { viewModel.loadFile() }

    Scaffold(
        topBar = { AppTopBar(title = "Schedule File", onBack = onBack) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            // Contoh pesan: "Schedule file not found"
            state.errorMessage != null -> EmptyState(state.errorMessage, Modifier.padding(padding))
            state.lines.isEmpty() -> EmptyState("File is empty", Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "Format: date | event | outfit | clothes",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // Setiap baris file ditampilkan apa adanya
                items(state.lines) { line ->
                    WhiteCard {
                        Text(text = line, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}