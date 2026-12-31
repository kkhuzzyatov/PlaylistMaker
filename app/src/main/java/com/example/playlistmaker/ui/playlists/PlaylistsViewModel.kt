package com.example.playlistmaker.ui.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.api.PlaylistsRepository
import com.example.playlistmaker.domain.api.TracksRepository
import kotlinx.coroutines.launch

class PlaylistsViewModel(
    lists: PlaylistsRepository,
    private val tracks: TracksRepository,
) : ViewModel() {
    val playlists = lists.getAllPlaylists()
    val favoriteList = tracks.getFavoriteTracks()

    fun removeFromFavorites(track: Track) {
        viewModelScope.launch { tracks.updateTrackFavoriteStatus(track, false) }
    }
}
