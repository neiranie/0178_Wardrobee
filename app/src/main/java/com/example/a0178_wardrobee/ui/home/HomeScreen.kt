package com.example.a0178_wardrobee.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a0178_wardrobee.ui.AppViewModelProvider
import com.example.a0178_wardrobee.ui.components.Chip
import com.example.a0178_wardrobee.ui.components.comicSurface
import com.example.a0178_wardrobee.ui.components.inkBottomLine
import com.example.a0178_wardrobee.ui.components.IconBox
import com.example.a0178_wardrobee.ui.components.LoadingState
import com.example.a0178_wardrobee.ui.components.SectionTitle
import com.example.a0178_wardrobee.ui.components.WhiteCard
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.Blue700
import com.example.a0178_wardrobee.ui.theme.Dimens
import com.example.a0178_wardrobee.ui.theme.HeaderGradient
import com.example.a0178_wardrobee.ui.theme.TextDark
import com.example.a0178_wardrobee.ui.theme.TextGray
import com.example.a0178_wardrobee.util.Formatters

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
        // ----- Header biru: tanggal hari ini, sapaan, huruf awal nama, dan role -----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(HeaderGradient, Dimens.HeaderShape)
                .inkBottomLine()
                .statusBarsPadding()
                .padding(
                    start = Dimens.ScreenPadding,
                    end = Dimens.ScreenPadding,
                    top = Dimens.HeaderTopSpacing,
                    bottom = 24.dp
                )
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = Formatters.displayDate(Formatters.today()),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "Hello, ${state.profile?.nama ?: "-"}",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    // Lingkaran putih berisi huruf awal nama
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .comicSurface(shape = CircleShape, shadowOffset = Dimens.SmallShadowOffset)
                    ) {
                        Text(
                            text = state.profile?.nama?.take(1)?.uppercase() ?: "?",
                            style = MaterialTheme.typography.titleLarge,
                            color = Blue600
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Chip(
                    text = if (state.profile?.isAdmin == true) "Admin" else "User",
                    background = Color.White,
                    textColor = Blue700
                )
                state.errorMessage?.let {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = it, color = Color.White, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing),
            modifier = Modifier.padding(Dimens.ScreenPadding)
        ) {
            // ----- Kartu outfit hari ini -----
            WhiteCard(onClick = onOpenSchedule) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBox(icon = Icons.Filled.DateRange)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Today's Outfit",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDark,
                        modifier = Modifier.weight(1f)
                    )
                    Chip(text = "${state.todaySchedules.size} planned")
                }
                Spacer(modifier = Modifier.height(12.dp))
                if (state.todaySchedules.isEmpty()) {
                    Text(
                        text = "No outfit planned for today",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextGray
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.todaySchedules.forEach { schedule ->
                            Column {
                                Text(
                                    text = "${schedule.acara}: ${schedule.outfits?.nama ?: "-"}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextDark
                                )
                                val clothes = schedule.outfits?.clothesNames.orEmpty()
                                if (clothes.isNotBlank()) {
                                    Text(
                                        text = clothes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextGray
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ----- Ringkasan data dalam kartu 2 kolom -----
            Spacer(modifier = Modifier.height(4.dp))
            SectionTitle("My Wardrobe")
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing)) {
                StatCard(
                    title = "Clothes",
                    count = state.clothesCount,
                    icon = Icons.AutoMirrored.Filled.List,
                    onClick = onOpenClothes,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Outfits",
                    count = state.outfitCount,
                    icon = Icons.Filled.Favorite,
                    onClick = onOpenOutfits,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Dimens.ItemSpacing)) {
                StatCard(
                    title = "Categories",
                    count = state.categoryCount,
                    icon = Icons.Filled.Menu,
                    onClick = onOpenCategories,
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    title = "Wishlist",
                    count = state.wishlistCount,
                    icon = Icons.Filled.ShoppingCart,
                    onClick = onOpenWishlist,
                    modifier = Modifier.weight(1f)
                )
            }

            // ----- Menu cepat (lebar penuh) -----
            Spacer(modifier = Modifier.height(4.dp))
            SectionTitle("Quick Menu")
            MenuRow(
                title = "Plan Schedule",
                subtitle = "Choose an outfit for a date",
                icon = Icons.Filled.DateRange,
                onClick = onOpenSchedule
            )
            // Menu Manage Users hanya untuk Admin
            if (state.profile?.isAdmin == true) {
                MenuRow(
                    title = "Manage Users",
                    subtitle = "Change user roles",
                    icon = Icons.Filled.AccountCircle,
                    onClick = onOpenManageUsers
                )
            }
        }
    }
}

// Kartu ringkasan: ikon, jumlah data (biru besar), dan nama menu
@Composable
private fun StatCard(
    title: String,
    count: Int,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    WhiteCard(modifier = modifier, onClick = onClick) {
        IconBox(icon = icon)
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = count.toString(), style = MaterialTheme.typography.headlineSmall, color = Blue600)
        Text(text = title, style = MaterialTheme.typography.bodyMedium, color = TextGray)
    }
}

// Baris menu lebar penuh: ikon, judul, keterangan, dan panah ke kanan
@Composable
private fun MenuRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    WhiteCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBox(icon = icon)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, color = TextDark)
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = TextGray)
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = TextDark
            )
        }
    }
}