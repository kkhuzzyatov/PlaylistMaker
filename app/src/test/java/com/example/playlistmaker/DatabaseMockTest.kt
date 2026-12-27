package com.example.playlistmaker

import com.example.playlistmaker.data.DatabaseMock
import com.example.playlistmaker.data.PlaylistsRepositoryImpl
import com.example.playlistmaker.data.SearchHistoryRepositoryImpl
import com.example.playlistmaker.data.TracksRepositoryImpl
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class DatabaseMockTest {
    private val database = DatabaseMock()
    private val playlists = PlaylistsRepositoryImpl(database)
    private val tracks = TracksRepositoryImpl(database, database::searchTracks)
    private val history = SearchHistoryRepositoryImpl(database)

    @Test
    fun demoContentAndSearch() = runBlocking {
        assertEquals(8, tracks.searchTracks("beatles").size)
        assertEquals("Girl", tracks.searchTracks("GIRL").single().trackName)
        assertTrue(tracks.searchTracks("missing").isEmpty())
        assertEquals(2, playlists.getAllPlaylists().first().size)
    }

    @Test
    fun latestQueryMovesToFrontWithoutDuplicates() = runBlocking {
        history.addToHistory("Girl")
        history.addToHistory("queen")
        assertEquals(listOf("queen", "Girl", "Rammstein", "Bruno Mars"), history.getHistory().first())
    }

    @Test
    fun membershipAndFavoriteAreIndependent() = runBlocking {
        val track = tracks.searchTracks("Girl").single()
        playlists.addNewPlaylist("New", "Test")
        val created = playlists.getAllPlaylists().first().single { it.name == "New" }
        assertEquals("Test", created.description)
        tracks.addTrackToPlaylist(track.id, 1)
        repeat(2) { tracks.addTrackToPlaylist(track.id, created.id) }
        tracks.updateTrackFavoriteStatus(track, true)
        val saved = tracks.getFavoriteTracks().first().single()
        assertEquals(created.id, saved.playlistId)
        assertEquals(listOf(saved), playlists.getPlaylist(created.id).first()!!.tracks)
        playlists.deletePlaylistById(created.id)
        assertNull(playlists.getPlaylist(created.id).first())
        assertEquals(1L, tracks.getFavoriteTracks().first().single().playlistId)
        tracks.removeTrackFromPlaylist(track.id, 1)
        assertTrue(playlists.getPlaylist(1).first()!!.tracks.isEmpty())
        tracks.updateTrackFavoriteStatus(track, false)
        assertTrue(tracks.getFavoriteTracks().first().isEmpty())
        assertEquals(track, tracks.getTrackByNameAndArtist(track).first())
    }
}
