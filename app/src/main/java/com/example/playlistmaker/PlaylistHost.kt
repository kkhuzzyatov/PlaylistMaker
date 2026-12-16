package com.example.playlistmaker

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable

enum class PlaylistScreen {
    MAIN,
    SEARCH,
    SETTINGS,
    TRACK_DETAILS,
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
        composable(PlaylistScreen.SEARCH.name) {
            val searchViewModel: SearchViewModel = viewModel(factory = SearchViewModel.getViewModelFactory())
            SearchScreen(
                searchViewModel = searchViewModel,
                navigateToDetailScreen = { track ->
                    navController.currentBackStackEntry?.savedStateHandle?.set("selected_track", track)
                    navigateTo(PlaylistScreen.TRACK_DETAILS)
                },
                navigateBack = { navController.popBackStack() },
            )
        }
        composable(PlaylistScreen.SETTINGS.name) { SettingsScreen() }
        composable(PlaylistScreen.TRACK_DETAILS.name) {
            val track = navController.previousBackStackEntry?.savedStateHandle?.get<Track>("selected_track")
            TrackDetailsScreen(track = track, navigateBack = { navController.popBackStack() })
        }
    }
}
