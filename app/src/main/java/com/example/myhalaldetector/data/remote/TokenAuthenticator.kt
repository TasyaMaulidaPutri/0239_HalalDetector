package com.example.myhalaldetector.data.remote

import com.example.myhalaldetector.data.local.SessionManager
import com.example.myhalaldetector.data.remote.dto.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * Dipanggil otomatis oleh OkHttp saat server membalas 401 (REQ-AUTH-5).
 * Alur: ambil refresh token -> panggil /auth/refresh -> simpan token baru -> ulangi request.
 * Jika refresh gagal, sesi dihapus dan aplikasi kembali ke Login (REQ-AUTH-6).
 */
class TokenAuthenticator(
    private val sessionManager: SessionManager,
    private val refreshApi: ApiService,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // 401 dari login/register/refresh bukan karena token kedaluwarsa
        if (AuthInterceptor.isPublicEndpoint(response.request.url.encodedPath)) return null
        // Sudah dicoba sekali dan tetap 401 -> berhenti
        if (response.priorResponse != null) return null

        synchronized(this) {
            return runBlocking<Request?> {
                val failedToken = response.request.header("Authorization")?.removePrefix("Bearer ")
                val currentToken = sessionManager.getAccessToken()

                // Request lain sudah memperbarui token saat kita menunggu -> pakai token baru
                if (currentToken != null && currentToken != failedToken) {
                    return@runBlocking response.request.withToken(currentToken)
                }

                val refreshToken = sessionManager.getRefreshToken() ?: run {
                    sessionManager.expireSession()
                    return@runBlocking null
                }

                val result = try {
                    refreshApi.refresh(RefreshRequest(refreshToken))
                } catch (e: Exception) {
                    // Gangguan jaringan: jangan paksa logout, biarkan request gagal saja
                    return@runBlocking null
                }

                val newTokens = if (result.isSuccessful) result.body()?.data else null
                if (newTokens == null) {
                    // Refresh token ditolak server (kedaluwarsa/dicabut) -> kembali ke Login
                    sessionManager.expireSession()
                    null
                } else {
                    sessionManager.saveTokens(newTokens.accessToken, newTokens.refreshToken)
                    response.request.withToken(newTokens.accessToken)
                }
            }
        }
    }

    private fun Request.withToken(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()
}