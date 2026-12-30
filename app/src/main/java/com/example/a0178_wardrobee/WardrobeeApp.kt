package com.example.a0178_wardrobee

import android.app.Application
import com.example.a0178_wardrobee.data.AppContainer

// Dijalankan sekali saat aplikasi dibuka. Daftarkan di AndroidManifest dengan android:name=".WardrobeeApp"
class WardrobeeApp : Application() {
    // Tempat semua objek bersama (API, repository, TokenManager), dibuat sekali saja
    lateinit var container: AppContainer

    // Dipanggil saat aplikasi pertama kali dijalankan
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}