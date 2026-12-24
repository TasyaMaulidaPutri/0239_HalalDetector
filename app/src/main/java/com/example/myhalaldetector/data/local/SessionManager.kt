package com.example.myhalaldetector.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

// Membuat satu file DataStore bernama "session" untuk seluruh aplikasi.
// (Mirip getSharedPreferences("session", ...) pada SharedPreferences.)
private val Context.dataStore by preferencesDataStore(name = "session")

/**
 * Menyimpan token dan data sesi di DataStore (REQ-AUTH-8).
 * Semua fungsi simpan/baca memakai `suspend`, jadi dipanggil dari coroutine
 * (mis. viewModelScope.launch) dan tidak membuat UI macet.
 */
class SessionManager(private val context: Context) {

    // Daftar "kunci" (key) untuk setiap data yang disimpan
    private object Keys {
        val ACCESS_TOKEN = stringPreferencesKey("access_token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
    }

    // Sinyal "sesi berakhir": dikirim saat refresh token ditolak server,
    // supaya aplikasi otomatis kembali ke halaman Login (REQ-AUTH-6).
    private val _sessionExpired = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sessionExpired: SharedFlow<Unit> = _sessionExpired

    // Nama & email dalam bentuk Flow: UI otomatis ter-update kalau nilainya berubah.
    val userName: Flow<String> = context.dataStore.data.map { it[Keys.USER_NAME].orEmpty() }
    val userEmail: Flow<String> = context.dataStore.data.map { it[Keys.USER_EMAIL].orEmpty() }

    // ---------- BACA ----------
    suspend fun getAccessToken(): String? = read(Keys.ACCESS_TOKEN)
    suspend fun getRefreshToken(): String? = read(Keys.REFRESH_TOKEN)

    /** Dianggap sudah login kalau refresh token tersimpan. */
    suspend fun isLoggedIn(): Boolean = getRefreshToken() != null

    suspend fun isOnboardingDone(): Boolean =
        context.dataStore.data.first()[Keys.ONBOARDING_DONE] ?: false

    // ---------- SIMPAN ----------
    /** Dipanggil setelah login berhasil dan setelah refresh token. */
    suspend fun saveTokens(accessToken: String, refreshToken: String) {
        context.dataStore.edit {
            it[Keys.ACCESS_TOKEN] = accessToken
            it[Keys.REFRESH_TOKEN] = refreshToken
        }
    }

    suspend fun saveUser(name: String, email: String) {
        context.dataStore.edit {
            it[Keys.USER_NAME] = name
            it[Keys.USER_EMAIL] = email
        }
    }

    suspend fun setOnboardingDone() {
        context.dataStore.edit { it[Keys.ONBOARDING_DONE] = true }
    }

    // ---------- HAPUS ----------
    /** Dipanggil saat logout: token & data user dihapus (status onboarding tetap). */
    suspend fun clearSession() {
        context.dataStore.edit {
            it.remove(Keys.ACCESS_TOKEN)
            it.remove(Keys.REFRESH_TOKEN)
            it.remove(Keys.USER_NAME)
            it.remove(Keys.USER_EMAIL)
        }
    }

    /** Hapus sesi lalu kirim sinyal agar aplikasi kembali ke Login. */
    suspend fun expireSession() {
        clearSession()
        _sessionExpired.tryEmit(Unit)
    }

    private suspend fun read(key: Preferences.Key<String>): String? =
        context.dataStore.data.first()[key]
}