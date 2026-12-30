package com.example.a0178_wardrobee.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.WhiteCard
import com.example.a0178_wardrobee.ui.theme.Blue500
import com.example.a0178_wardrobee.ui.theme.Blue700

// Layar Home (menu bawah: Home)
@Composable
fun HomeScreen(
    onOpenClothes: () -> Unit,
    onOpenOutfits: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenWishlist: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenManageUsers: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val state = viewModel.uiState

    LaunchedEffect(Unit) { viewModel.loadHome() }

    if (state.isLoading && state.profile == null) {
        LoadingState()
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // ----- Header biru: sapaan dan outfit hari ini -----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(listOf(Blue500, Blue700)),
                    shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                )
                .statusBarsPadding()
                .padding(20.dp)
        ) {
            Column {
                Text(text = "Hello,", color = Color.White.copy(alpha = 0.85f))
                Text(
                    text = state.profile?.nama ?: "-",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = if (state.profile?.isAdmin == true) "Admin" else "User",
                    color = Color.White.copy(alpha = 0.85f),
                    style = MaterialTheme.typography.bodySmall
                )
                state.errorMessage?.let {
                    Text(text = it, color = Color.White, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Kotak transparan berisi outfit hari ini
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Row {
                        Icon(Icons.Filled.DateRange, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "Today's Outfit", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    if (state.todaySchedules.isEmpty()) {
                        Text(text = "No outfit planned for today", color = Color.White.copy(alpha = 0.9f))
                    } else {
                        state.todaySchedules.forEach { schedule ->
                            Text(
                                text = "${schedule.acara}: ${schedule.outfits?.nama ?: "-"}",
                                color = Color.White,
                                fontWeight = FontWeight.Medium
                            )
                            val clothes = schedule.outfits?.clothesNames.orEmpty()
                            if (clothes.isNotBlank()) {
                                Text(
                                    text = clothes,
                                    color = Color.White.copy(alpha = 0.85f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
        }

        // ----- Menu ringkasan berbentuk kartu (2 kolom) -----
        Column(modifier = Modifier.padding(16.dp)) {
            Row {
                MenuCard(
                    title = "Clothes",
                    subtitle = "${state.clothesCount} items",
                    icon = Icons.AutoMirrored.Filled.List,
                    onClick = onOpenClothes,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                MenuCard(
                    title = "Outfits",
                    subtitle = "${state.outfitCount} outfits",
                    icon = Icons.Filled.Favorite,
                    onClick = onOpenOutfits,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row {
                MenuCard(
                    title = "Categories",
                    subtitle = "${state.categoryCount} categories",
                    icon = Icons.Filled.Menu,
                    onClick = onOpenCategories,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                MenuCard(
                    title = "Wishlist",
                    subtitle = "${state.wishlistCount} items",
                    icon = Icons.Filled.ShoppingCart,
                    onClick = onOpenWishlist,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row {
                MenuCard(
                    title = "Schedule",
                    subtitle = "Plan your outfits",
                    icon = Icons.Filled.DateRange,
                    onClick = onOpenSchedule,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                // Menu Manage Users hanya untuk Admin
                if (state.profile?.isAdmin == true) {
                    MenuCard(
                        title = "Manage Users",
                        subtitle = "Change user roles",
                        icon = Icons.Filled.AccountCircle,
                        onClick = onOpenManageUsers,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

// Kartu menu dengan ikon, judul, dan keterangan
@Composable
private fun MenuCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    WhiteCard(modifier = modifier, onClick = onClick) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = title, fontWeight = FontWeight.SemiBold)
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}