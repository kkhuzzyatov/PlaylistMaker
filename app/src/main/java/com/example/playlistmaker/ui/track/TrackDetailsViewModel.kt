package com.example.playlistmaker.ui.track

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.api.PlaylistsRepository
import com.example.playlistmaker.domain.api.TracksRepository
import kotlinx.coroutines.launch

class TrackDetailsViewModel(
    track: Track,
    lists: PlaylistsRepository,
    private val tracks: TracksRepository,
) : ViewModel() {
    val playlists = lists.getAllPlaylists()
    val currentTrack = tracks.observeTrack(track)

    fun addTrackToPlaylist(track: Track, playlistId: Long) {
        viewModelScope.launch { tracks.addTrackToPlaylist(track, playlistId) }
    }

    fun setFavorite(track: Track, isFavorite: Boolean) {
        viewModelScope.launch { tracks.updateTrackFavoriteStatus(track, isFavorite) }
    }
}
