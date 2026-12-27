package com.example.playlistmaker

import com.example.playlistmaker.domain.Track
import android.net.Uri
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.google.gson.Gson

enum class PlaylistScreen {
    MAIN,
    SEARCH,
    SETTINGS,
    TRACK_DETAILS,
}

@Composable
fun PlaylistHost(
    modifier: Modifier = Modifier,
    startDestination: String = PlaylistScreen.MAIN.name,
    navController: NavHostController,
    gson: Gson,
    searchViewModel: SearchViewModel,
) {
    fun navigateTo(screen: PlaylistScreen) {
        navController.navigate(screen.name)
    }

    NavHost(navController = navController, startDestination = startDestination, modifier = modifier) {
        composable(PlaylistScreen.MAIN.name) {
            MainScreen(
                onSearchClick = { navigateTo(PlaylistScreen.SEARCH) },
                onSettingsClick = { navigateTo(PlaylistScreen.SETTINGS) },
            )
        }
        composable(PlaylistScreen.SEARCH.name) {
            SearchScreen(
                searchViewModel = searchViewModel,
                navigateToDetailScreen = { track ->
                    val trackJson = Uri.encode(gson.toJson(track))
                    navController.navigate("${PlaylistScreen.TRACK_DETAILS.name}/$trackJson")
                },
                navigateBack = { navController.popBackStack() },
            )
        }
        composable(PlaylistScreen.SETTINGS.name) { SettingsScreen() }
        composable("${PlaylistScreen.TRACK_DETAILS.name}/{trackJson}") { backStackEntry ->
            val trackJson = backStackEntry.arguments?.getString("trackJson")
            val track = trackJson?.let { json ->
                runCatching { gson.fromJson(json, Track::class.java) }.getOrNull()
            }
            TrackDetailsScreen(track = track, navigateBack = { navController.popBackStack() })
        }
    }
}
