package com.example.a0178_wardrobee.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.a0178_wardrobee.ui.components.inkTopLine
import com.example.a0178_wardrobee.ui.theme.Blue600
import com.example.a0178_wardrobee.ui.theme.White

// Data satu menu di menu bawah
private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Home", Icons.Filled.Home),
    BottomItem(Routes.CLOTHES, "Clothes", Icons.AutoMirrored.Filled.List),
    BottomItem(Routes.OUTFITS, "Outfits", Icons.Filled.Favorite),
    BottomItem(Routes.SCHEDULE, "Schedule", Icons.Filled.DateRange),
    BottomItem(Routes.PROFILE, "Profile", Icons.Filled.Person)
)

// Menu bawah: Home, Clothes, Outfits, Schedule, Profile.
// Lebar penuh, biru, dan ada garis gelap tebal di atasnya (gaya komik).
// NavigationBar otomatis memberi jarak dari gesture bar HP, jadi ikon tidak tertutup.
@Composable
fun BottomBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    NavigationBar(
        modifier = Modifier.inkTopLine(),
        containerColor = Blue600,
        tonalElevation = 0.dp
    ) {
        bottomItems.forEach { item ->
            NavigationBarItem(
                selected = currentRoute == item.route,
                onClick = { onNavigate(item.route) },
                icon = { Icon(item.icon, contentDescription = item.label) },
                label = { Text(item.label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    // Menu yang aktif: ikon biru di dalam kapsul putih, teks putih
                    selectedIconColor = Blue600,
                    selectedTextColor = White,
                    indicatorColor = White,
                    // Menu yang tidak aktif: putih agak transparan
                    unselectedIconColor = Color.White.copy(alpha = 0.8f),
                    unselectedTextColor = Color.White.copy(alpha = 0.8f)
                )
            )
        }
    }
}