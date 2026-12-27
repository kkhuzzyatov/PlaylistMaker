package com.example.playlistmaker.data

import com.example.playlistmaker.domain.api.TracksRepository
import com.example.playlistmaker.domain.Track
import kotlinx.coroutines.flow.Flow

class TracksRepositoryImpl(private val database: DatabaseMock) : TracksRepository {
    override suspend fun searchTracks(expression: String): List<Track> =
        database.searchTracks(expression)

    override fun getTrackByNameAndArtist(track: Track): Flow<Track?> =
        database.getTrackByNameAndArtist(track)

    override fun getFavoriteTracks(): Flow<List<Track>> =
        database.getFavoriteTracks()

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) =
        database.updateTrackFavoriteStatus(track, isFavorite)

    override suspend fun addTrackToPlaylist(trackId: Long, playlistId: Long) =
        database.addTrackToPlaylist(trackId, playlistId)

    override suspend fun removeTrackFromPlaylist(trackId: Long, playlistId: Long) =
        database.removeTrackFromPlaylist(trackId, playlistId)
}
