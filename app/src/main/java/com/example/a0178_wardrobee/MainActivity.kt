package com.example.a0178_wardrobee

import android.os.Bundle
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.a0178_wardrobee.ui.navigation.AppNavHost
import com.example.a0178_wardrobee.ui.theme.WardrobeeTheme

// Activity utama: membaca status login lalu menampilkan halaman yang sesuai
class MainActivity : ComponentActivity() {
    // Dipanggil pertama kali saat Activity dibuat
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Tampilan memenuhi layar sampai ke area status bar.
        // Ikon status bar dibuat putih (dark) karena setiap layar punya header biru di atas,
        // ikon navigasi HP dibuat gelap (light) karena bagian bawah layar berwarna terang.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        // Ambil container berisi repository dan TokenManager dari WardrobeeApp
        val container = (application as WardrobeeApp).container

        setContent {
            WardrobeeTheme {
                // Status login: null = masih dibaca, true = sudah login, false = belum login
                val isLoggedIn by container.tokenManager.isLoggedIn.collectAsState(initial = null)
                // true jika sesi berakhir karena token kedaluwarsa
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