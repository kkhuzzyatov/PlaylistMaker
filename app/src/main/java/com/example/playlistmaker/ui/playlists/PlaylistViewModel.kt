package com.example.playlistmaker.ui.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.api.PlaylistsRepository
import com.example.playlistmaker.domain.api.TracksRepository
import kotlinx.coroutines.launch

class PlaylistViewModel(
    repository: PlaylistsRepository,
    private val tracks: TracksRepository,
    private val playlistId: Long,
) : ViewModel() {
    val playlist = repository.getPlaylist(playlistId)

    fun removeTrack(trackId: Long) {
        viewModelScope.launch { tracks.removeTrackFromPlaylist(trackId, playlistId) }
    }
}
