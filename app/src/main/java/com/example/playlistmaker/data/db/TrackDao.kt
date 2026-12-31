package com.example.playlistmaker.data.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Query("SELECT * FROM tracks WHERE trackId = :id")
    fun observeTrack(id: Long): Flow<TrackEntity?>

    @Query("SELECT * FROM tracks WHERE trackName = :title AND artistName = :artist LIMIT 1")
    fun findTrack(title: String, artist: String): Flow<TrackEntity?>

    @Query("SELECT * FROM tracks WHERE favorite = 1")
    fun getFavoriteTracks(): Flow<List<TrackEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTrack(track: TrackEntity)

    @Query("UPDATE tracks SET favorite = :favorite WHERE trackId = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Transaction
    suspend fun updateFavorite(track: TrackEntity, favorite: Boolean) {
        insertTrack(track)
        setFavorite(track.trackId, favorite)
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLink(link: PlaylistTrackEntity)

    @Transaction
    suspend fun addToPlaylist(track: TrackEntity, playlistId: Long) {
        insertTrack(track)
        insertLink(PlaylistTrackEntity(playlistId, track.trackId))
    }

    @Delete
    suspend fun removeLink(link: PlaylistTrackEntity): Int

    @Query("""
        DELETE FROM tracks
        WHERE trackId = :trackId AND favorite = 0
        AND NOT EXISTS (SELECT 1 FROM playlist_tracks WHERE trackId = :trackId)
    """)
    suspend fun deleteUnusedTrack(trackId: Long)

    @Transaction
    suspend fun removeFromPlaylist(link: PlaylistTrackEntity) {
        if (removeLink(link) > 0) deleteUnusedTrack(link.trackId)
    }
}
