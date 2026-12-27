package com.example.playlistmaker.data

import com.example.playlistmaker.data.db.AppDatabase
import com.example.playlistmaker.data.db.PlaylistEntity
import com.example.playlistmaker.domain.api.PlaylistsRepository
import kotlinx.coroutines.flow.map

class PlaylistsRepositoryImpl(database: AppDatabase) : PlaylistsRepository {
    private val dao = database.playlistDao()

    override fun getAllPlaylists() = dao.getAllPlaylists().map { rows ->
        rows.map { it.toPlaylist() }
    }

    override fun getPlaylist(playlistId: Long) = dao.getPlaylist(playlistId).map { it?.toPlaylist() }

    override suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?) =
        dao.insertPlaylist(PlaylistEntity(name = name, description = description, coverImageUri = coverImageUri))

    override suspend fun deletePlaylistById(id: Long) = dao.deletePlaylistById(id)
}
