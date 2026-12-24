package com.example.a0178_wardrobee.ui

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.a0178_wardrobee.WardrobeeApp
import com.example.a0178_wardrobee.ui.auth.LoginViewModel
import com.example.a0178_wardrobee.ui.auth.RegisterViewModel
import com.example.a0178_wardrobee.ui.home.HomeViewModel

// Tempat membuat semua ViewModel aplikasi
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { LoginViewModel(wardrobeeApp().container.authRepository) }
        initializer { RegisterViewModel(wardrobeeApp().container.authRepository) }
        initializer { HomeViewModel(wardrobeeApp().container.authRepository) }
    }
}

fun CreationExtras.wardrobeeApp(): WardrobeeApp =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as WardrobeeApp