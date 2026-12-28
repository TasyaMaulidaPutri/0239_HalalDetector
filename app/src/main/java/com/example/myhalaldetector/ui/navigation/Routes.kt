package com.example.myhalaldetector.ui.navigation

/** Nama rute semua halaman (Navigation Compose). */
object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val LOGIN = "login?registered={registered}"
    const val REGISTER = "register"
    const val MAIN = "main"

    fun login(registered: Boolean = false) = "login?registered=$registered"

    // Tab di dalam bottom navigation
    const val HOME = "home"
    const val HISTORY = "history"
    const val FAVORITES = "favorites"
    const val AVOIDED = "avoided"
    const val PROFILE = "profile"
    // Halaman di luar tab
    const val SCAN = "scan"
    const val SCAN_DETAIL = "scan_detail/{id}"
    fun scanDetail(id: Int) = "scan_detail/$id"
}