package com.example.playlistmaker.domain.api

import com.example.playlistmaker.domain.Track
import kotlinx.coroutines.flow.Flow

interface TracksRepository {
    suspend fun searchTracks(expression: String): List<Track>
    fun observeTrack(track: Track): Flow<Track?>
    fun getTrackByNameAndArtist(track: Track): Flow<Track?>
    fun getFavoriteTracks(): Flow<List<Track>>
    suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean)
    suspend fun addTrackToPlaylist(trackId: Long, playlistId: Long)
    suspend fun removeTrackFromPlaylist(trackId: Long, playlistId: Long)
}
