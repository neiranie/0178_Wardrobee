package com.example.a0178_wardrobee.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a0178_wardrobee.WardrobeeApp
import com.example.a0178_wardrobee.data.AppContainer
import com.example.a0178_wardrobee.ui.admin.ManageUsersViewModel
import com.example.a0178_wardrobee.ui.auth.LoginViewModel
import com.example.a0178_wardrobee.ui.auth.RegisterViewModel
import com.example.a0178_wardrobee.ui.category.CategoryViewModel
import com.example.a0178_wardrobee.ui.clothes.ClothesFormViewModel
import com.example.a0178_wardrobee.ui.clothes.ClothesViewModel
import com.example.a0178_wardrobee.ui.home.HomeViewModel
import com.example.a0178_wardrobee.ui.outfit.OutfitFormViewModel
import com.example.a0178_wardrobee.ui.outfit.OutfitViewModel
import com.example.a0178_wardrobee.ui.profile.ProfileViewModel
import com.example.a0178_wardrobee.ui.schedule.ScheduleFileViewModel
import com.example.a0178_wardrobee.ui.schedule.ScheduleFormViewModel
import com.example.a0178_wardrobee.ui.schedule.ScheduleViewModel
import com.example.a0178_wardrobee.ui.wishlist.WishlistViewModel

// Tempat membuat semua ViewModel aplikasi beserta repository yang dibutuhkan
object AppViewModelProvider {
    val Factory = viewModelFactory {
        // Login dan Register
        initializer { LoginViewModel(container().authRepository) }
        initializer { RegisterViewModel(container().authRepository) }

        // Home dan Profile
        initializer {
            val c = container()
            HomeViewModel(
                c.authRepository,
                c.clothesRepository,
                c.outfitRepository,
                c.categoryRepository,
                c.scheduleRepository,
                c.wishlistRepository
            )
        }
        initializer { ProfileViewModel(container().authRepository) }

        // CRUD Kategori dan Pakaian
        initializer { CategoryViewModel(container().categoryRepository) }
        initializer { ClothesViewModel(container().clothesRepository) }
        initializer { ClothesFormViewModel(container().clothesRepository, container().categoryRepository) }

        // CRUD Outfit
        initializer { OutfitViewModel(container().outfitRepository) }
        initializer { OutfitFormViewModel(container().outfitRepository, container().clothesRepository) }

        // CRUD Jadwal dan file jadwal
        initializer {
            val c = container()
            ScheduleViewModel(c.scheduleRepository, c.authRepository, c.scheduleFileManager)
        }
        initializer { ScheduleFormViewModel(container().scheduleRepository, container().outfitRepository) }
        initializer { ScheduleFileViewModel(container().authRepository, container().scheduleFileManager) }

        // CRUD Wishlist
        initializer { WishlistViewModel(container().wishlistRepository) }

        // Manage Users (Admin)
        initializer { ManageUsersViewModel(container().userRepository, container().authRepository) }
    }
}

// Mengambil AppContainer dari WardrobeeApp
fun CreationExtras.container(): AppContainer =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WardrobeeApp).container