package com.example.playlistmaker

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

enum class PlaylistScreen {
    MAIN,
    SEARCH,
    SETTINGS,
}

@Composable
fun PlaylistHost(navController: NavHostController) {
    fun navigateTo(screen: PlaylistScreen) {
        navController.navigate(screen.name)
    }

    NavHost(navController = navController, startDestination = PlaylistScreen.MAIN.name) {
        composable(PlaylistScreen.MAIN.name) {
            MainScreen(
                onSearchClick = { navigateTo(PlaylistScreen.SEARCH) },
                onSettingsClick = { navigateTo(PlaylistScreen.SETTINGS) },
            )
        }
        composable(PlaylistScreen.SEARCH.name) { SearchScreen() }
        composable(PlaylistScreen.SETTINGS.name) { SettingsScreen() }
    }
}
