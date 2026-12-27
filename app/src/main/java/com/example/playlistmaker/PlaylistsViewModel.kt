package com.example.playlistmaker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.api.PlaylistsRepository
import com.example.playlistmaker.domain.api.TracksRepository
import kotlinx.coroutines.launch

class PlaylistsViewModel(
    private val lists: PlaylistsRepository,
    private val tracks: TracksRepository,
) : ViewModel() {
    val playlists = lists.getAllPlaylists()
    val favoriteList = tracks.getFavoriteTracks()

    fun observeTrack(track: Track) = tracks.getTrackByNameAndArtist(track)

    fun createNewPlaylist(name: String, description: String) {
        if (name.isBlank()) return
        viewModelScope.launch { lists.addNewPlaylist(name.trim(), description.trim()) }
    }

    fun addTrackToPlaylist(trackId: Long, playlistId: Long) {
        viewModelScope.launch { tracks.addTrackToPlaylist(trackId, playlistId) }
    }

    fun toggleFavorite(track: Track) {
        viewModelScope.launch { tracks.updateTrackFavoriteStatus(track, !track.favorite) }
    }

    suspend fun removeTrackFromPlaylist(trackId: Long, playlistId: Long) =
        tracks.removeTrackFromPlaylist(trackId, playlistId)

    suspend fun deletePlaylistById(id: Long) = lists.deletePlaylistById(id)
}
