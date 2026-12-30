package com.example.a0178_wardrobee.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.data.model.Profile
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.ConfirmDialog
import com.example.a0178_wardrobee.ui.components.ErrorState
import com.example.a0178_wardrobee.ui.components.IconBox
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.SectionTitle
import com.example.a0178_wardrobee.ui.components.WhiteCard
import com.example.a0178_wardrobee.ui.components.comicSurface
import com.example.a0178_wardrobee.ui.components.inkBottomLine
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.Blue700
import com.example.a0178_wardrobee.ui.theme.BorderSoft
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.HeaderGradient
import com.example.a0178_wardrobee.ui.theme.TextDark
import com.example.a0178_wardrobee.ui.theme.TextGray

// Layar Profile (menu bawah: Profile): data akun, menu Categories, Wishlist,
// Manage Users (khusus Admin), dan Logout
@Composable
fun ProfileScreen(
    onOpenCategories: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenManageUsers: () -> Unit,
    viewModel: ProfileViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.uiState
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.loadProfile() }

    val profile = state.profile
    when {
        state.isLoading -> LoadingState()
        profile == null -> ErrorState(
            message = state.errorMessage ?: "Failed to load profile",
            onRetry = viewModel::loadProfile
        )
        else -> Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            ProfileHeader(profile)

            Column(
                verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
                modifier = Modifier.padding(Dimens.ScreenPadding)
            ) {
                SectionTitle("Menu")
                // Semua menu dalam satu kartu, dipisah garis tipis
                WhiteCard(contentPadding = PaddingValues(vertical = 6.dp)) {
                    ProfileMenu("Categories", "Group your clothes", Icons.Filled.Menu, onOpenCategories)
                    MenuDivider()
                    ProfileMenu("Wishlist", "Items you want to buy", Icons.Filled.ShoppingCart, onOpenWishlist)
                    if (profile.isAdmin) {
                        MenuDivider()
                        ProfileMenu(
                            "Manage Users",
                            "Change user roles",
                            Icons.Filled.AccountCircle,
                            onOpenManageUsers
                        )
                    }
                }

                SectionTitle("Account")
                WhiteCard(contentPadding = PaddingValues(vertical = 6.dp)) {
                    ProfileMenu(
                        title = "Logout",
                        subtitle = "Sign out from this device",
                        icon = Icons.AutoMirrored.Filled.ExitToApp,
                        onClick = { showLogoutDialog = true }
                    )
                }
            }
        }
    }

    // Konfirmasi sebelum Logout
    if (showLogoutDialog) {
        ConfirmDialog(
            title = "Logout",
            message = "Are you sure you want to log out?",
            confirmText = "Logout",
            icon = Icons.AutoMirrored.Filled.ExitToApp,
            // Logout bukan aksi hapus, jadi dialognya tetap biru
            isDestructive = false,
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }
}

// Header biru berisi huruf awal nama, nama, email, dan role. Ada garis gelap tebal di bawahnya.
@Composable
private fun ProfileHeader(profile: Profile) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .background(HeaderGradient, Dimens.HeaderShape)
            .inkBottomLine()
            .statusBarsPadding()
            .padding(
                start = Dimens.ScreenPadding,
                end = Dimens.ScreenPadding,
                top = Dimens.HeaderTopSpacing + 8.dp,
                bottom = 28.dp
            )
    ) {
        // Lingkaran putih bergaris tepi tebal berisi huruf awal nama
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(84.dp)
                .comicSurface(shape = CircleShape)
        ) {
            Text(
                text = profile.nama.take(1).uppercase(),
                style = MaterialTheme.typography.headlineMedium,
                color = Blue600
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = profile.nama,
            style = MaterialTheme.typography.headlineSmall,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = profile.email,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(10.dp))
        Chip(
            text = if (profile.isAdmin) "Admin" else "User",
            background = Color.White,
            textColor = Blue700
        )
    }
}

// Garis pemisah antar menu
@Composable
private fun MenuDivider() {
    HorizontalDivider(
        color = BorderSoft,
        thickness = 1.5.dp,
        modifier = Modifier.padding(start = Dimens.CardPadding + Dimens.IconBoxSize + 12.dp, end = Dimens.CardPadding)
    )
}

// Satu baris menu di Profile: ikon, judul, keterangan, dan panah ke kanan
@Composable
private fun ProfileMenu(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = Dimens.CardPadding, vertical = 10.dp)
    ) {
        IconBox(icon = icon)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextDark
            )
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextGray)
        }
        Icon(
            Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextDark
        )
    }
}