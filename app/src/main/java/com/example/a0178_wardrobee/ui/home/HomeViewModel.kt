package com.example.a0178_wardrobee.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a0178_wardrobee.data.model.Profile
import com.example.a0178_wardrobee.data.model.Schedule
import com.example.a0178_wardrobee.data.repository.AuthRepository
import com.example.a0178_wardrobee.data.repository.CategoryRepository
import com.example.a0178_wardrobee.data.repository.ClothesRepository
import com.example.a0178_wardrobee.data.repository.OutfitRepository
import com.example.a0178_wardrobee.data.repository.ScheduleRepository
import com.example.a0178_wardrobee.data.repository.WishlistRepository
import com.example.a0178_wardrobee.util.Formatters
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

// Data yang tampil di Home
data class HomeUiState(
    val profile: Profile? = null,
    val todaySchedules: List<Schedule> = emptyList(),
    val clothesCount: Int = 0,
    val outfitCount: Int = 0,
    val categoryCount: Int = 0,
    val wishlistCount: Int = 0,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

// Logika Home: sapaan nama, outfit hari ini, dan jumlah data
class HomeViewModel(
    private val authRepository: AuthRepository,
    private val clothesRepository: ClothesRepository,
    private val outfitRepository: OutfitRepository,
    private val categoryRepository: CategoryRepository,
    private val scheduleRepository: ScheduleRepository,
    private val wishlistRepository: WishlistRepository
) : ViewModel() {

    // Data Home saat ini
    var uiState by mutableStateOf(HomeUiState())
        private set

    // Mengambil semua data yang ditampilkan di Home
    fun loadHome() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)

            // Semua data diambil bersamaan supaya lebih cepat
            val profile = async { authRepository.getMyProfile() }
            val today = async { scheduleRepository.getSchedulesByDate(Formatters.today()) }
            val clothes = async { clothesRepository.getClothes() }
            val outfits = async { outfitRepository.getOutfits() }
            val categories = async { categoryRepository.getCategories() }
            val wishlists = async { wishlistRepository.getWishlists() }

            // await: menunggu hasil dari proses async di atas
            val profileResult = profile.await()
            uiState = HomeUiState(
                profile = profileResult.getOrNull(),
                todaySchedules = today.await().getOrDefault(emptyList()),
                clothesCount = clothes.await().getOrNull()?.size ?: 0,
                outfitCount = outfits.await().getOrNull()?.size ?: 0,
                categoryCount = categories.await().getOrNull()?.size ?: 0,
                wishlistCount = wishlists.await().getOrNull()?.size ?: 0,
                isLoading = false,
                errorMessage = profileResult.exceptionOrNull()?.message
            )
        }
    }
}