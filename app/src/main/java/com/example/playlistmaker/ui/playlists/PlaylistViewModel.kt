package com.example.playlistmaker.ui.playlists

import androidx.lifecycle.ViewModel
import com.example.playlistmaker.domain.api.PlaylistsRepository

class PlaylistViewModel(repository: PlaylistsRepository, playlistId: Long) : ViewModel() {
    val playlist = repository.getPlaylist(playlistId)
}
