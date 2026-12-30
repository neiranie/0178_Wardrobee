package com.example.a0178_wardrobee

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.a0178_wardrobee.ui.navigation.AppNavHost
import com.example.a0178_wardrobee.ui.theme.WardrobeeTheme

// Activity utama: membaca status login lalu menampilkan halaman yang sesuai
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as WardrobeeApp).container

        setContent {
            WardrobeeTheme {
                val isLoggedIn by container.tokenManager.isLoggedIn.collectAsState(initial = null)
                val sessionExpired by container.tokenManager.sessionExpired.collectAsState()

                // Tunggu sampai status login selesai dibaca dari DataStore
                isLoggedIn?.let { loggedIn ->
                    AppNavHost(
                        isLoggedIn = loggedIn,
                        sessionExpired = sessionExpired,
                        onSessionExpiredShown = container.tokenManager::resetSessionExpired
                    )
                }
            }
        }
    }
}