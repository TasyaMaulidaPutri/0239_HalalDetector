package com.example.myhalaldetector.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.myhalaldetector.HalalDetectorApp
import com.example.myhalaldetector.ui.auth.LoginViewModel
import com.example.myhalaldetector.ui.auth.RegisterViewModel
import com.example.myhalaldetector.ui.avoided.AvoidedViewModel
import com.example.myhalaldetector.ui.onboarding.OnboardingViewModel
import com.example.myhalaldetector.ui.profile.ProfileViewModel
import com.example.myhalaldetector.ui.scan.ScanViewModel
import com.example.myhalaldetector.ui.splash.SplashViewModel
import androidx.lifecycle.createSavedStateHandle
import com.example.myhalaldetector.ui.favorite.FavoriteViewModel
import com.example.myhalaldetector.ui.history.HistoryViewModel
import com.example.myhalaldetector.ui.history.ScanDetailViewModel

/**
 * Factory untuk membuat semua ViewModel beserta dependency-nya.
 * Pemakaian di layar: viewModel(factory = AppViewModelProvider.Factory)
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { SplashViewModel(app().container.authRepository) }
        initializer { OnboardingViewModel(app().container.authRepository) }
        initializer { LoginViewModel(app().container.authRepository) }
        initializer { RegisterViewModel(app().container.authRepository) }
        initializer { ProfileViewModel(app().container.authRepository, app().container.sessionManager) }
        initializer { AvoidedViewModel(app().container.avoidedRepository) }
        initializer {
            ScanViewModel(
                app().container.scanRepository,
                app().container.avoidedRepository,
                app().container.imageStorage,
                app().container.textRecognizer,
            )
        }
        initializer { HistoryViewModel(app().container.historyRepository, app().container.imageStorage) }
        initializer { FavoriteViewModel(app().container.historyRepository, app().container.imageStorage) }
        initializer {
            ScanDetailViewModel(
                createSavedStateHandle(), // berisi argumen "id" dari rute navigasi
                app().container.historyRepository,
                app().container.imageStorage,
            )
        }
    }
}

/** Mengambil HalalDetectorApp (Application) supaya bisa mengakses AppContainer. */
fun CreationExtras.app(): HalalDetectorApp = this[APPLICATION_KEY] as HalalDetectorApp