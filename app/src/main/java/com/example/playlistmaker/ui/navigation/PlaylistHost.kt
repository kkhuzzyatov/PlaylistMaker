package com.example.playlistmaker.ui.navigation

import android.net.Uri
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.ui.favorites.FavoritesScreen
import com.example.playlistmaker.ui.home.MainScreen
import com.example.playlistmaker.ui.playlists.NewPlaylistScreen
import com.example.playlistmaker.ui.playlists.PlaylistScreen
import com.example.playlistmaker.ui.playlists.PlaylistsScreen
import com.example.playlistmaker.ui.playlists.PlaylistsViewModel
import com.example.playlistmaker.ui.search.SearchScreen
import com.example.playlistmaker.ui.search.SearchViewModel
import com.example.playlistmaker.ui.settings.SettingsScreen
import com.example.playlistmaker.ui.track.TrackDetailsScreen
import com.google.gson.Gson
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

enum class Destination {
    MAIN,
    SEARCH,
    SETTINGS,
    TRACK_DETAILS,
    PLAYLISTS,
    PLAYLIST,
    NEW_PLAYLIST,
    FAVORITES,
}

@Composable
fun PlaylistHost(
    modifier: Modifier = Modifier,
    startDestination: String = Destination.MAIN.name,
    navController: NavHostController,
    gson: Gson,
    searchViewModel: SearchViewModel,
    playlistsViewModel: PlaylistsViewModel,
    dark: Boolean,
    changeTheme: (Boolean) -> Unit,
) {
    fun navigateTo(screen: Destination) {
        navController.navigate(screen.name)
    }

    fun navigateToTrack(track: Track) {
        val trackJson = Uri.encode(gson.toJson(track))
        navController.navigate("${Destination.TRACK_DETAILS.name}/$trackJson")
    }

    NavHost(navController = navController, startDestination = startDestination, modifier = modifier.safeDrawingPadding()) {
        composable(Destination.MAIN.name) {
            MainScreen(
                onPlaylistsClick = { navigateTo(Destination.PLAYLISTS) },
                onFavoritesClick = { navigateTo(Destination.FAVORITES) },
                onSearchClick = { navigateTo(Destination.SEARCH) },
                onSettingsClick = { navigateTo(Destination.SETTINGS) },
            )
        }
        composable(Destination.SEARCH.name) {
            SearchScreen(
                searchViewModel = searchViewModel,
                navigateToDetailScreen = ::navigateToTrack,
                navigateBack = { navController.popBackStack() },
            )
        }
        composable(Destination.PLAYLISTS.name) {
            PlaylistsScreen(
                model = playlistsViewModel,
                navigateToPlaylist = { id -> navController.navigate("${Destination.PLAYLIST.name}/$id") },
                create = { navigateTo(Destination.NEW_PLAYLIST) },
                back = { navController.popBackStack() },
            )
        }
        composable(
            route = "${Destination.PLAYLIST.name}/{playlistId}",
            arguments = listOf(navArgument("playlistId") { type = NavType.LongType }),
        ) { entry ->
            val playlistId = requireNotNull(entry.arguments).getLong("playlistId")
            PlaylistScreen(
                modifier = Modifier,
                playlistViewModel = koinViewModel { parametersOf(playlistId) },
                navigateToTrack = ::navigateToTrack,
                navigateBack = { navController.popBackStack() },
            )
        }
        composable(Destination.NEW_PLAYLIST.name) {
            NewPlaylistScreen(koinViewModel()) { navController.popBackStack() }
        }
        composable(Destination.FAVORITES.name) {
            val favorites by playlistsViewModel.favoriteList.collectAsState(emptyList())
            FavoritesScreen(
                favoriteList = favorites,
                onRemoveFromFavorites = playlistsViewModel::removeFromFavorites,
                navigateToTrack = ::navigateToTrack,
                back = { navController.popBackStack() },
            )
        }
        composable(Destination.SETTINGS.name) { SettingsScreen(dark, changeTheme) }
        composable("${Destination.TRACK_DETAILS.name}/{trackJson}") { backStackEntry ->
            val trackJson = backStackEntry.arguments?.getString("trackJson")
            val track = trackJson?.let { json ->
                runCatching { gson.fromJson(json, Track::class.java) }.getOrNull()
            }
            TrackDetailsScreen(
                model = if (track != null) koinViewModel { parametersOf(track) } else null,
                back = { navController.popBackStack() },
            )
        }
    }
}
