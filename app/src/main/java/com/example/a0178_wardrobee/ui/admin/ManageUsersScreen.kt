package com.example.a0178_wardrobee.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.data.model.Profile
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.AppTopBar
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.ConfirmDialog
import com.example.a0178_wardrobee.ui.components.EmptyState
import com.example.a0178_wardrobee.ui.components.ErrorState
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.ShowMessage
import com.example.a0178_wardrobee.ui.components.WhiteCard

// Layar Manage Users. Menu ini hanya muncul untuk Admin.
@Composable
fun ManageUsersScreen(
    onBack: () -> Unit,
    viewModel: ManageUsersViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.uiState
    var changing by remember { mutableStateOf<Profile?>(null) }

    LaunchedEffect(Unit) { viewModel.loadUsers() }
    ShowMessage(viewModel.message, viewModel::clearMessage)

    Scaffold(
        topBar = { AppTopBar(title = "Manage Users", onBack = onBack) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            state.errorMessage != null -> ErrorState(
                message = state.errorMessage,
                onRetry = viewModel::loadUsers,
                modifier = Modifier.padding(padding)
            )
            state.items.isEmpty() -> EmptyState("No users found", Modifier.padding(padding))
            else -> LazyColumn(
                modifier = Modifier.padding(padding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.items, key = { it.id }) { profile ->
                    val isMe = profile.id == viewModel.currentUserId
                    WhiteCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isMe) "${profile.nama} (You)" else profile.nama,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = profile.email,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Chip(text = if (profile.isAdmin) "Admin" else "User")
                            }
                            // Admin tidak bisa mengubah role akunnya sendiri
                            if (!isMe) {
                                OutlinedButton(
                                    onClick = { changing = profile },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(if (profile.isAdmin) "Make User" else "Make Admin")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Konfirmasi sebelum mengubah role
    changing?.let { profile ->
        val newRole = if (profile.isAdmin) "User" else "Admin"
        ConfirmDialog(
            title = "Change Role",
            message = "Change ${profile.nama}'s role to $newRole?",
            confirmText = "Change",
            onConfirm = {
                viewModel.toggleRole(profile)
                changing = null
            },
            onDismiss = { changing = null }
        )
    }
}