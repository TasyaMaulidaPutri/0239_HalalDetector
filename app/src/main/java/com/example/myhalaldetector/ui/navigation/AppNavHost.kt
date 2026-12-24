package com.example.myhalaldetector.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myhalaldetector.data.local.SessionManager
import com.example.myhalaldetector.ui.auth.LoginScreen
import com.example.myhalaldetector.ui.auth.RegisterScreen
import com.example.myhalaldetector.ui.main.MainScreen
import com.example.myhalaldetector.ui.onboarding.OnboardingScreen
import com.example.myhalaldetector.ui.splash.SplashScreen

/** Navigasi utama aplikasi: Splash -> Onboarding -> Login/Register -> Main (bottom nav). */
@Composable
fun AppNavHost(
    sessionManager: SessionManager,
    navController: NavHostController = rememberNavController(),
) {
    // Refresh token gagal -> kembali ke Login dan hapus semua halaman sebelumnya (REQ-AUTH-6)
    LaunchedEffect(Unit) {
        sessionManager.sessionExpired.collect {
            navController.navigate(Routes.login()) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            SplashScreen(
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinished = {
                    navController.navigate(Routes.login()) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                },
            )
        }

        composable(
            route = Routes.LOGIN,
            arguments = listOf(navArgument("registered") {
                type = NavType.BoolType
                defaultValue = false
            }),
        ) { entry ->
            LoginScreen(
                justRegistered = entry.arguments?.getBoolean("registered") ?: false,
                onLoginSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onRegisterClick = { navController.navigate(Routes.REGISTER) },
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.login(registered = true)) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() },
            )
        }

        composable(Routes.MAIN) {
            MainScreen(
                onLoggedOut = {
                    navController.navigate(Routes.login()) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
            )
        }
    }
}