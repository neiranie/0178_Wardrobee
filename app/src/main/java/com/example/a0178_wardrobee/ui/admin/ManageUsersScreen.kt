package com.example.a0178_wardrobee.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.a0178_wardrobee.ui.components.SearchField
import com.example.a0178_wardrobee.ui.components.ShowMessage
import com.example.a0178_wardrobee.ui.components.WhiteCard
import com.example.a0178_wardrobee.ui.components.comicSurface
import com.example.a0178_wardrobee.ui.theme.Blue100
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.Blue700
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.Ink
import com.example.a0178_wardrobee.ui.theme.TextDark
import com.example.a0178_wardrobee.ui.theme.TextGray

// Layar Manage Users dengan kolom pencarian (nama atau email). Menu ini hanya muncul untuk Admin.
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
        topBar = { AppTopBar(title = "Manage Users", subtitle = "Change user roles", onBack = onBack) }
    ) { padding ->
        // Daftar yang tampil (sudah disaring sesuai kata kunci)
        val shown = viewModel.filteredItems

        Column(modifier = Modifier.padding(padding)) {
            // Kolom pencarian berdasarkan nama atau email
            SearchField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::onSearchChange,
                placeholder = "Search name or email",
                modifier = Modifier.padding(
                    start = Dimens.ScreenPadding,
                    end = Dimens.ScreenPadding,
                    top = Dimens.ScreenPadding
                )
            )

            when {
                state.isLoading -> LoadingState()
                state.errorMessage != null -> ErrorState(state.errorMessage, viewModel::loadUsers)
                state.items.isEmpty() -> EmptyState(
                    icon = Icons.Filled.AccountCircle,
                    title = "No users found",
                    message = "Registered users will appear here"
                )
                // Ada pengguna, tetapi tidak ada yang cocok dengan kata kunci
                shown.isEmpty() -> EmptyState(
                    icon = Icons.Filled.Search,
                    title = "No results found",
                    message = "Try another name or email"
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(
                        start = Dimens.ScreenPadding,
                        end = Dimens.ScreenPadding,
                        top = Dimens.ItemSpacing,
                        bottom = Dimens.ScreenPadding
                    ),
                    verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing)
                ) {
                    item {
                        Text(
                            text = "${shown.size} users",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextGray
                        )
                    }
                    items(shown, key = { it.id }) { profile ->
                        val isMe = profile.id == viewModel.currentUserId
                        UserCard(
                            profile = profile,
                            isMe = isMe,
                            onChangeRole = { changing = profile }
                        )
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
            icon = Icons.Filled.AccountCircle,
            isDestructive = false,
            onConfirm = {
                viewModel.toggleRole(profile)
                changing = null
            },
            onDismiss = { changing = null }
        )
    }
}

// Kartu satu pengguna: huruf awal nama, nama, email, role, dan tombol ubah role
@Composable
private fun UserCard(profile: Profile, isMe: Boolean, onChangeRole: () -> Unit) {
    WhiteCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(Dimens.IconBoxSize)
                    .background(Blue100, CircleShape)
                    .border(Dimens.BorderWidth, Ink, CircleShape)
            ) {
                Text(
                    text = profile.nama.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isMe) "${profile.nama} (You)" else profile.nama,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = profile.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                // Admin = chip biru tua, User = chip biru muda
                if (profile.isAdmin) {
                    Chip(text = "Admin", background = Blue600, textColor = Color.White)
                } else {
                    Chip(text = "User")
                }
            }
            // Admin tidak bisa mengubah role akunnya sendiri
            if (!isMe) {
                Spacer(modifier = Modifier.width(8.dp))
                // Tombol kapsul putih bergaris tepi tebal untuk mengubah role
                Text(
                    text = if (profile.isAdmin) "Make User" else "Make Admin",
                    style = MaterialTheme.typography.labelMedium,
                    color = Blue700,
                    modifier = Modifier
                        .comicSurface(shape = Dimens.PillShape, shadowOffset = Dimens.SmallShadowOffset)
                        .clip(Dimens.PillShape)
                        .clickable(role = Role.Button, onClick = onChangeRole)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}