package com.example.a0178_wardrobee.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// DataStore: penyimpanan kecil di HP, data tetap ada walau aplikasi ditutup
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

// Menyimpan Access Token, Refresh Token, dan ID pengguna di HP (REQ-AUTH-05)
class TokenManager(private val context: Context) {

    companion object {
        // Kunci (nama) untuk setiap data yang disimpan
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val USER_ID = stringPreferencesKey("user_id")
    }

    // Bernilai true selama masih ada token (pengguna masih login)
    val isLoggedIn: Flow<Boolean> = context.dataStore.data.map { prefs ->
        !prefs[ACCESS_TOKEN].isNullOrBlank()
    }

    // Bernilai true kalau sesi berakhir karena token tidak bisa diperbarui (bukan karena Logout).
    // Dipakai untuk menampilkan pesan "Session expired" (REQ-AUTH-09)
    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired: StateFlow<Boolean> = _sessionExpired.asStateFlow()

    // Dipanggil TokenAuthenticator saat Refresh Token ditolak server
    fun markSessionExpired() {
        _sessionExpired.value = true
    }

    // Dipanggil setelah pesan "Session expired" ditampilkan
    fun resetSessionExpired() {
        _sessionExpired.value = false
    }

    // Mengambil Access Token yang tersimpan (null jika belum login)
    suspend fun getAccessToken(): String? = context.dataStore.data.first()[ACCESS_TOKEN]

    // Mengambil Refresh Token yang tersimpan (null jika belum login)
    suspend fun getRefreshToken(): String? = context.dataStore.data.first()[REFRESH_TOKEN]

    // Dipakai untuk nama file jadwal_outfit_<id_user>.txt dan menandai akun sendiri
    suspend fun getUserId(): String? = context.dataStore.data.first()[USER_ID]

    // Dipanggil setelah Login berhasil
    suspend fun saveSession(accessToken: String, refreshToken: String, userId: String) {
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = accessToken
            prefs[REFRESH_TOKEN] = refreshToken
            prefs[USER_ID] = userId
        }
    }

    // Dipanggil setelah token berhasil diperbarui (REQ-AUTH-08)
    suspend fun updateTokens(accessToken: String, refreshToken: String) {
        context.dataStore.edit { prefs ->
            prefs[ACCESS_TOKEN] = accessToken
            prefs[REFRESH_TOKEN] = refreshToken
        }
    }

    // Dipanggil saat Logout atau sesi berakhir (REQ-AUTH-09, REQ-AUTH-10)
    suspend fun clearSession() {
        context.dataStore.edit { prefs -> prefs.clear() }
    }
}