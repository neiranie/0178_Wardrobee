package com.example.a0178_wardrobee.ui.navigation

import android.widget.Toast
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a0178_wardrobee.ui.admin.ManageUsersScreen
import com.example.a0178_wardrobee.ui.auth.LoginScreen
import com.example.a0178_wardrobee.ui.auth.RegisterScreen
import com.example.a0178_wardrobee.ui.category.CategoryScreen
import com.example.a0178_wardrobee.ui.clothes.ClothesFormScreen
import com.example.a0178_wardrobee.ui.clothes.ClothesScreen
import com.example.a0178_wardrobee.ui.home.HomeScreen
import com.example.a0178_wardrobee.ui.outfit.OutfitFormScreen
import com.example.a0178_wardrobee.ui.outfit.OutfitScreen
import com.example.a0178_wardrobee.ui.profile.ProfileScreen
import com.example.a0178_wardrobee.ui.schedule.ScheduleFileScreen
import com.example.a0178_wardrobee.ui.schedule.ScheduleFormScreen
import com.example.a0178_wardrobee.ui.schedule.ScheduleScreen
import com.example.a0178_wardrobee.ui.wishlist.WishlistScreen

// Mengatur semua halaman aplikasi dan menu bawah
@Composable
fun AppNavHost(
    isLoggedIn: Boolean,
    sessionExpired: Boolean,
    onSessionExpiredShown: () -> Unit
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Halaman pertama: Home kalau masih ada sesi, Login kalau belum (REQ-AUTH-06)
    val startDestination = remember { if (isLoggedIn) Routes.HOME else Routes.LOGIN }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute != null && currentRoute in Routes.bottomRoutes
    val expired by rememberUpdatedState(sessionExpired)

    // Kalau sesi dihapus (Logout atau token tidak bisa diperbarui), kembali ke Login
    LaunchedEffect(isLoggedIn) {
        val current = navController.currentDestination?.route
        if (!isLoggedIn && current != null && current != Routes.LOGIN && current != Routes.REGISTER) {
            if (expired) {
                Toast.makeText(context, "Session expired. Please log in again", Toast.LENGTH_LONG).show()
                onSessionExpiredShown()
            }
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomBar(currentRoute = currentRoute) { route -> navController.navigateToTab(route) }
            }
        },
        // Jarak status bar diatur oleh setiap layar, jadi di sini dikosongkan
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            // ----- Login dan Register -----
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onRegisterClick = { navController.navigate(Routes.REGISTER) }
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    onRegisterSuccess = { navController.popBackStack() },
                    onLoginClick = { navController.popBackStack() }
                )
            }

            // ----- Menu bawah -----
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenClothes = { navController.navigateToTab(Routes.CLOTHES) },
                    onOpenOutfits = { navController.navigateToTab(Routes.OUTFITS) },
                    onOpenCategories = { navController.navigate(Routes.CATEGORIES) },
                    onOpenWishlist = { navController.navigate(Routes.WISHLIST) },
                    onOpenSchedule = { navController.navigateToTab(Routes.SCHEDULE) },
                    onOpenManageUsers = { navController.navigate(Routes.MANAGE_USERS) }
                )
            }
            composable(Routes.CLOTHES) {
                ClothesScreen(
                    onAdd = { navController.navigate(Routes.clothesForm()) },
                    onEdit = { id -> navController.navigate(Routes.clothesForm(id)) }
                )
            }
            composable(Routes.OUTFITS) {
                OutfitScreen(
                    onAdd = { navController.navigate(Routes.outfitForm()) },
                    onEdit = { id -> navController.navigate(Routes.outfitForm(id)) }
                )
            }
            composable(Routes.SCHEDULE) {
                ScheduleScreen(
                    onAdd = { navController.navigate(Routes.scheduleForm()) },
                    onEdit = { id -> navController.navigate(Routes.scheduleForm(id)) },
                    onOpenFile = { navController.navigate(Routes.SCHEDULE_FILE) }
                )
            }
            composable(Routes.PROFILE) {
                ProfileScreen(
                    onOpenCategories = { navController.navigate(Routes.CATEGORIES) },
                    onOpenWishlist = { navController.navigate(Routes.WISHLIST) },
                    onOpenManageUsers = { navController.navigate(Routes.MANAGE_USERS) }
                )
            }

            // ----- Halaman lain -----
            composable(Routes.CATEGORIES) {
                CategoryScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.WISHLIST) {
                WishlistScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.MANAGE_USERS) {
                ManageUsersScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.SCHEDULE_FILE) {
                ScheduleFileScreen(onBack = { navController.popBackStack() })
            }

            // ----- Form dengan id opsional (-1 artinya tambah data baru) -----
            composable(
                route = "${Routes.CLOTHES_FORM}?${Routes.ARG_ID}={${Routes.ARG_ID}}",
                arguments = listOf(navArgument(Routes.ARG_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { entry ->
                ClothesFormScreen(
                    clothesId = entry.arguments?.getLong(Routes.ARG_ID).toIdOrNull(),
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "${Routes.OUTFIT_FORM}?${Routes.ARG_ID}={${Routes.ARG_ID}}",
                arguments = listOf(navArgument(Routes.ARG_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { entry ->
                OutfitFormScreen(
                    outfitId = entry.arguments?.getLong(Routes.ARG_ID).toIdOrNull(),
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "${Routes.SCHEDULE_FORM}?${Routes.ARG_ID}={${Routes.ARG_ID}}",
                arguments = listOf(navArgument(Routes.ARG_ID) {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { entry ->
                ScheduleFormScreen(
                    scheduleId = entry.arguments?.getLong(Routes.ARG_ID).toIdOrNull(),
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}

// Pindah antar menu bawah tanpa menumpuk halaman yang sama berkali-kali
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

// Mengubah -1 (tidak ada id) menjadi null
private fun Long?.toIdOrNull(): Long? = if (this == null || this < 0) null else this