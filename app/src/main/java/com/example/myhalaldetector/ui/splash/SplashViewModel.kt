package com.example.myhalaldetector.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myhalaldetector.data.repository.AuthRepository
import com.example.myhalaldetector.ui.navigation.Routes
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Menentukan halaman pertama: Onboarding (pertama kali), Main (sudah login), atau Login. */
class SplashViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _destination = MutableStateFlow<String?>(null)
    val destination: StateFlow<String?> = _destination

    init {
        viewModelScope.launch {
            delay(1200) // tampilkan logo sebentar
            _destination.value = when {
                !authRepository.isOnboardingDone() -> Routes.ONBOARDING
                authRepository.isLoggedIn() -> Routes.MAIN
                else -> Routes.login()
            }
        }
    }
}