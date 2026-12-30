package com.example.a0178_wardrobee

import android.app.Application
import com.example.a0178_wardrobee.data.AppContainer

// Dijalankan sekali saat aplikasi dibuka. Daftarkan di AndroidManifest dengan android:name=".WardrobeeApp"
class WardrobeeApp : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}