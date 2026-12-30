package com.example.a0178_wardrobee.data.remote

import com.example.a0178_wardrobee.data.local.TokenManager
import com.example.a0178_wardrobee.data.model.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

// Saat server membalas 401, minta Access Token baru memakai Refresh Token (REQ-AUTH-08).
// Kalau Refresh Token juga ditolak, sesi dihapus dan pengguna kembali ke Login (REQ-AUTH-09).
class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: AuthApi
) : Authenticator {

    // Dijalankan otomatis oleh OkHttp setiap kali server membalas 401 (token tidak berlaku)
    override fun authenticate(route: Route?, response: Response): Request? {
        // Login yang gagal tidak perlu diulang
        if (response.request.url.encodedPath.startsWith("/auth/v1/token")) return null
        // Sudah pernah dicoba sekali, jangan diulang terus
        if (response.priorResponse != null) return null

        // synchronized: hanya satu permintaan yang memperbarui token dalam satu waktu
        synchronized(this) {
            val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")
            val currentToken = runBlocking { tokenManager.getAccessToken() }

            // Token sudah diperbarui oleh permintaan lain, langsung pakai token baru
            if (!currentToken.isNullOrBlank() && currentToken != failedToken) {
                return withToken(response.request, currentToken)
            }

            // Tidak ada Refresh Token: tidak bisa diperbarui
            val refreshToken = runBlocking { tokenManager.getRefreshToken() } ?: return null

            val result = try {
                refreshApi.refreshToken(RefreshRequest(refreshToken)).execute()
            } catch (e: Exception) {
                // Tidak ada internet: jangan hapus sesi
                return null
            }

            val newAccess = result.body()?.accessToken
            val newRefresh = result.body()?.refreshToken

            if (!result.isSuccessful || newAccess == null || newRefresh == null) {
                // Tandai sesi berakhir supaya aplikasi menampilkan "Session expired"
                tokenManager.markSessionExpired()
                runBlocking { tokenManager.clearSession() }
                return null
            }

            // Simpan token baru, lalu ulangi permintaan dengan token baru
            runBlocking { tokenManager.updateTokens(newAccess, newRefresh) }
            return withToken(response.request, newAccess)
        }
    }

    // Membuat ulang permintaan dengan header Authorization yang baru
    private fun withToken(request: Request, token: String): Request =
        request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
}