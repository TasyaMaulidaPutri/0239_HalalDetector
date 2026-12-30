package com.example.myhalaldetector.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NoFood
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.NoFood
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myhalaldetector.ui.avoided.AvoidedScreen
import com.example.myhalaldetector.ui.components.ComingSoon
import com.example.myhalaldetector.ui.favorite.FavoriteScreen
import com.example.myhalaldetector.ui.history.HistoryScreen
import com.example.myhalaldetector.ui.history.ScanDetailScreen
import com.example.myhalaldetector.ui.home.HomeScreen
import com.example.myhalaldetector.ui.navigation.Routes
import com.example.myhalaldetector.ui.profile.ProfileScreen
import com.example.myhalaldetector.ui.scan.ScanScreen

private data class BottomItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val icon: ImageVector,
)

// 5 menu di bottom navigation (SRS 4.1)
private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Beranda", Icons.Filled.Home, Icons.Outlined.Home),
    BottomItem(Routes.HISTORY, "Riwayat", Icons.Filled.History, Icons.Outlined.History),
    BottomItem(Routes.FAVORITES, "Favorit", Icons.Filled.Favorite, Icons.Outlined.FavoriteBorder),
    BottomItem(Routes.AVOIDED, "Dihindari", Icons.Filled.NoFood, Icons.Outlined.NoFood),
    BottomItem(Routes.PROFILE, "Profil", Icons.Filled.Person, Icons.Outlined.Person),
)

/** Halaman utama setelah login, berisi bottom navigation. */
@Composable
fun MainScreen(onLoggedOut: () -> Unit) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                bottomItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(Routes.HOME)
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(if (selected) item.selectedIcon else item.icon, contentDescription = item.label) },
                        label = { Text(item.label) },
                    )
                }
            }
        },
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(padding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    onOpenScan = { navController.navigate(Routes.SCAN) { launchSingleTop = true } },
                    onOpenAvoided = { navController.navigate(Routes.AVOIDED) { launchSingleTop = true } },
                )
            }
            // Menu di bawah ini diisi di tahap berikutnya
            composable(Routes.HISTORY) {
                HistoryScreen(onOpenDetail = { id -> navController.navigate(Routes.scanDetail(id)) })
            }
            composable(Routes.FAVORITES) {
                FavoriteScreen(onOpenDetail = { id -> navController.navigate(Routes.scanDetail(id)) })
            }
            composable(Routes.AVOIDED) { AvoidedScreen() }
            composable(Routes.PROFILE) { ProfileScreen(onLoggedOut = onLoggedOut) }
            composable(Routes.SCAN) { ScanScreen(onBack = { navController.popBackStack() }) }
            composable(
                route = Routes.SCAN_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.IntType }),
            ) {
                ScanDetailScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}