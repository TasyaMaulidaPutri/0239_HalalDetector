package com.example.myhalaldetector.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myhalaldetector.data.local.SessionManager
import com.example.myhalaldetector.data.repository.AuthRepository
import com.example.myhalaldetector.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val joinedAt: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoggingOut: Boolean = false,
    val isLoggedOut: Boolean = false,
)

class ProfileViewModel(
    private val authRepository: AuthRepository,
    sessionManager: SessionManager,
) : ViewModel() {

    // Nama & email dibaca dari DataStore agar langsung tampil walau offline
    val userName: StateFlow<String> =
        sessionManager.userName.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
    val userEmail: StateFlow<String> =
        sessionManager.userEmail.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    /** Ambil data profil terbaru dari server (GET /auth/me). */
    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = authRepository.getProfile()) {
                is Resource.Success -> _uiState.update {
                    it.copy(isLoading = false, joinedAt = result.data.createdAt?.take(10))
                }
                is Resource.Error -> _uiState.update { it.copy(isLoading = false, errorMessage = result.message) }
            }
        }
    }

    /** Logout: cabut refresh token di server, hapus token lokal (REQ-AUTH-10). */
    fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true) }
            authRepository.logout()
            _uiState.update { it.copy(isLoggingOut = false, isLoggedOut = true) }
        }
    }
}