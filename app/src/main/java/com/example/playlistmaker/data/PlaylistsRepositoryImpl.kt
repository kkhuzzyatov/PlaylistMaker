package com.example.playlistmaker.data

import com.example.playlistmaker.data.db.AppDatabase
import com.example.playlistmaker.data.db.PlaylistEntity
import com.example.playlistmaker.domain.api.PlaylistsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class PlaylistsRepositoryImpl(
    database: AppDatabase,
    private val covers: PlaylistCoverStore,
) : PlaylistsRepository {
    private val dao = database.playlistDao()

    override fun getAllPlaylists() = dao.getAllPlaylists().map { rows ->
        rows.map { it.toPlaylist() }
    }

    override fun getPlaylist(playlistId: Long) = dao.getPlaylist(playlistId).map { it?.toPlaylist() }

    override suspend fun addNewPlaylist(name: String, description: String, coverImageUri: String?) =
        withContext(Dispatchers.IO) {
            val localUri = coverImageUri?.let(covers::copyFrom)
            try {
                dao.insertPlaylist(PlaylistEntity(name = name, description = description, coverImageUri = localUri))
            } catch (error: Exception) {
                localUri?.let(covers::delete)
                throw error
            }
        }

    override suspend fun deletePlaylistById(id: Long) {
        withContext(Dispatchers.IO) {
            val uri = dao.getCoverUri(id)
            dao.deletePlaylistById(id)
            uri?.let(covers::delete)
        }
    }
}
