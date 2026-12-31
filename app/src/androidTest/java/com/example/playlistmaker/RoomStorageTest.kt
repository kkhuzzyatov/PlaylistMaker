package com.example.playlistmaker

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.playlistmaker.data.PlaylistsRepositoryImpl
import com.example.playlistmaker.data.PlaylistCoverStore
import com.example.playlistmaker.data.TracksRepositoryImpl
import com.example.playlistmaker.data.db.AppDatabase
import com.example.playlistmaker.domain.Track
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

private const val TEST_TRACK_ID = 12_345_678_901L

class RoomStorageTest {
    @Test
    fun persistsIndependentMembershipsAndFavorite() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "test-${UUID.randomUUID()}.db"
        suspend fun withDatabase(block: suspend (AppDatabase) -> Unit) {
            val db = Room.databaseBuilder(context, AppDatabase::class.java, name).build()
            try {
                block(db)
            } finally {
                db.close()
            }
        }
        fun tracks(db: AppDatabase) = TracksRepositoryImpl(db) { emptyList() }
        val song = Track(TEST_TRACK_ID, "Song", "Artist", "02:05")
        try {
            withDatabase { db ->
                val lists = PlaylistsRepositoryImpl(db, PlaylistCoverStore(context))
                val repo = tracks(db)
                lists.addNewPlaylist("First", "A")
                lists.addNewPlaylist("Second", "B")
                repo.addTrackToPlaylist(song, 1)
                repo.updateTrackFavoriteStatus(song, true)
                repeat(2) { repo.addTrackToPlaylist(song, 2) }
            }
            withDatabase { db ->
                val lists = PlaylistsRepositoryImpl(db, PlaylistCoverStore(context))
                val repo = tracks(db)
                assertEquals(listOf("First", "Second"), lists.getAllPlaylists().first().map { it.name })
                assertTrue(repo.observeTrack(song).first().favorite)
                val shared = song.copy(id = 22L)
                repo.addTrackToPlaylist(shared, 1)
                repo.addTrackToPlaylist(shared, 2)
                repo.removeTrackFromPlaylist(shared.id, 1)
                assertEquals(song.id, lists.getPlaylist(1).first()!!.tracks.single().id)
                assertTrue(lists.getPlaylist(2).first()!!.tracks.any { it.id == shared.id })
                repo.removeTrackFromPlaylist(shared.id, 2)
                assertNull(db.trackDao().observeTrack(shared.id).first())
                lists.deletePlaylistById(1)
                assertNull(lists.getPlaylist(1).first())
                assertEquals(song.id, lists.getPlaylist(2).first()!!.tracks.single().id)
                repo.removeTrackFromPlaylist(song.id, 2)
                assertTrue(lists.getPlaylist(2).first()!!.tracks.isEmpty())
                assertEquals(song.id, repo.getFavoriteTracks().first().single().id)
                repo.updateTrackFavoriteStatus(song, false)
                assertTrue(repo.getFavoriteTracks().first().isEmpty())
            }
        } finally {
            context.deleteDatabase(name)
        }
    }
}
