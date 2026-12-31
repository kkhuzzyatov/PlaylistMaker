package com.example.playlistmaker.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PlaylistDao {
    @Transaction
    @Query("SELECT * FROM playlists ORDER BY playlistId")
    fun getAllPlaylists(): Flow<List<PlaylistWithTracks>>

    @Transaction
    @Query("SELECT * FROM playlists WHERE playlistId = :id")
    fun getPlaylist(id: Long): Flow<PlaylistWithTracks?>

    @Insert
    suspend fun insertPlaylist(playlist: PlaylistEntity)

    @Query("SELECT coverImageUri FROM playlists WHERE playlistId = :id")
    suspend fun getCoverUri(id: Long): String?

    @Query("DELETE FROM playlists WHERE playlistId = :id")
    suspend fun deletePlaylistById(id: Long)
}
