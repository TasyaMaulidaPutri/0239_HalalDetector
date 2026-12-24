package com.example.myhalaldetector.data.repository

import com.example.myhalaldetector.data.local.SessionManager
import com.example.myhalaldetector.data.remote.ApiService
import com.example.myhalaldetector.data.remote.dto.LoginRequest
import com.example.myhalaldetector.data.remote.dto.RefreshRequest
import com.example.myhalaldetector.data.remote.dto.RegisterRequest
import com.example.myhalaldetector.data.remote.dto.UserDto
import com.example.myhalaldetector.util.Resource
import com.example.myhalaldetector.util.safeApiCall

/** Sumber data untuk fitur autentikasi (F1). ViewModel hanya berbicara dengan repository. */
class AuthRepository(
    private val api: ApiService,
    private val session: SessionManager,
) {
    suspend fun register(name: String, email: String, password: String): Resource<String> =
        when (val result = safeApiCall { api.register(RegisterRequest(name.trim(), email.trim(), password)) }) {
            is Resource.Success -> Resource.Success(result.data.message)
            is Resource.Error -> result
        }

    suspend fun login(email: String, password: String): Resource<UserDto> =
        when (val result = safeApiCall { api.login(LoginRequest(email.trim(), password)) }) {
            is Resource.Success -> {
                val data = result.data.data!!
                session.saveTokens(data.accessToken, data.refreshToken)
                session.saveUser(data.user.name, data.user.email)
                Resource.Success(data.user)
            }
            is Resource.Error -> result
        }

    suspend fun getProfile(): Resource<UserDto> =
        when (val result = safeApiCall { api.me() }) {
            is Resource.Success -> {
                val user = result.data.data!!
                session.saveUser(user.name, user.email)
                Resource.Success(user)
            }
            is Resource.Error -> result
        }

    /** Logout: cabut refresh token di server lalu hapus token lokal (REQ-AUTH-10). */
    suspend fun logout() {
        session.getRefreshToken()?.let { token ->
            // Token lokal tetap dihapus walaupun server tidak bisa dihubungi
            safeApiCall { api.logout(RefreshRequest(token)) }
        }
        session.clearSession()
    }

    suspend fun isLoggedIn(): Boolean = session.isLoggedIn()
    suspend fun isOnboardingDone(): Boolean = session.isOnboardingDone()
    suspend fun setOnboardingDone() = session.setOnboardingDone()
}