package com.example.playlistmaker.data.db

import androidx.room.*
import com.example.playlistmaker.domain.Playlist
import com.example.playlistmaker.domain.Track

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val trackId: Long,
    val trackName: String,
    val artistName: String,
    val trackTime: String,
    val artworkUrl: String,
    val favorite: Boolean,
) {
    fun toTrack(playlistId: Long? = null) =
        Track(trackId, trackName, artistName, trackTime, artworkUrl, favorite, playlistId)
}

fun Track.toEntity() = TrackEntity(id, trackName, artistName, trackTime, artworkUrl, favorite)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val playlistId: Long = 0,
    val name: String,
    val description: String,
    val coverImageUri: String?,
)

@Entity(
    tableName = "playlist_tracks",
    primaryKeys = ["playlistId", "trackId"],
    indices = [Index("trackId")],
    foreignKeys = [
        ForeignKey(
            entity = PlaylistEntity::class, parentColumns = ["playlistId"],
            childColumns = ["playlistId"], onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TrackEntity::class, parentColumns = ["trackId"],
            childColumns = ["trackId"], onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class PlaylistTrackEntity(val playlistId: Long, val trackId: Long)

data class PlaylistWithTracks(
    @Embedded val playlist: PlaylistEntity,
    @Relation(
        parentColumn = "playlistId",
        entityColumn = "trackId",
        associateBy = Junction(PlaylistTrackEntity::class),
    )
    val tracks: List<TrackEntity>,
) {
    fun toPlaylist() = with(playlist) {
        Playlist(playlistId, name, description, coverImageUri, tracks.map { it.toTrack(playlistId) })
    }
}

@Database(
    entities = [TrackEntity::class, PlaylistEntity::class, PlaylistTrackEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
    abstract fun trackDao(): TrackDao
}
