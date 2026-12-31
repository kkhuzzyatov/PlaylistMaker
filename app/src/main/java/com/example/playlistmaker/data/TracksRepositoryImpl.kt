package com.example.playlistmaker.data

import com.example.playlistmaker.data.db.*
import com.example.playlistmaker.domain.api.NetworkClient
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.api.TracksRepository
import kotlinx.coroutines.flow.map

class TracksRepositoryImpl(database: AppDatabase, private val search: NetworkClient) : TracksRepository {
    private val dao = database.trackDao()

    override suspend fun searchTracks(expression: String) = search.search(expression)

    override fun observeTrack(track: Track) =
        dao.observeTrack(track.id).map { it?.toTrack() ?: track }

    override fun getTrackByNameAndArtist(track: Track) =
        dao.findTrack(track.trackName, track.artistName).map { it?.toTrack() }

    override fun getFavoriteTracks() = dao.getFavoriteTracks().map { rows ->
        rows.map { it.toTrack() }
    }

    override suspend fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) =
        dao.updateFavorite(track.toEntity(), isFavorite)

    override suspend fun addTrackToPlaylist(track: Track, playlistId: Long) =
        dao.addToPlaylist(track.toEntity(), playlistId)

    override suspend fun removeTrackFromPlaylist(trackId: Long, playlistId: Long) =
        dao.removeFromPlaylist(PlaylistTrackEntity(playlistId, trackId))
}
