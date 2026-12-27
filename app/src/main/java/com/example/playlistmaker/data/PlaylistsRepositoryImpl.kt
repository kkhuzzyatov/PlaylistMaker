package com.example.playlistmaker.data

import com.example.playlistmaker.domain.api.PlaylistsRepository
import com.example.playlistmaker.domain.Playlist
import kotlinx.coroutines.flow.Flow

class PlaylistsRepositoryImpl(private val database: DatabaseMock) : PlaylistsRepository {
    override fun getAllPlaylists(): Flow<List<Playlist>> =
        database.getAllPlaylists()

    override fun getPlaylist(playlistId: Long): Flow<Playlist?> =
        database.getPlaylist(playlistId)

    override suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?) =
        database.addNewPlaylist(name, description, coverImageUri)

    override suspend fun deletePlaylistById(id: Long) =
        database.deletePlaylistById(id)
}
