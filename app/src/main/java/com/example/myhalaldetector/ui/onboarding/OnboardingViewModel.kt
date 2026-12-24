package com.example.myhalaldetector.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myhalaldetector.data.repository.AuthRepository
import kotlinx.coroutines.launch

class OnboardingViewModel(private val authRepository: AuthRepository) : ViewModel() {
    /** Simpan bahwa onboarding sudah dilihat, supaya tidak muncul lagi. */
    fun finish(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.setOnboardingDone()
            onDone()
        }
    }
}