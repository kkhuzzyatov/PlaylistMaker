package com.example.playlistmaker.data

import com.example.playlistmaker.domain.Playlist
import com.example.playlistmaker.domain.Track
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import java.util.concurrent.atomic.AtomicLong

class DatabaseMock {
    private val history = MutableStateFlow(listOf("Rammstein", "Queen", "Bruno Mars"))
    private val nextId = AtomicLong(2)
    private val playlists = MutableStateFlow(listOf(
        Playlist(1, "Best songs 2021", "My favorite tracks"),
        Playlist(2, "Summer Party", "Beach vibes"),
    ))
    private val tracks = MutableStateFlow(listOf(
        Track(1, "Yesterday (Remastered 2009)", "The Beatles", "2:55"),
        Track(2, "Here Comes The Sun (Remastered 2009)", "The Beatles", "4:01"),
        Track(3, "No Reply", "The Beatles", "5:12"),
        Track(4, "Let It Be", "The Beatles", "6:01"),
        Track(5, "Girl", "The Beatles", "4:11"),
        Track(6, "Michelle", "The Beatles", "3:01"),
        Track(7, "Eleanor Rigby", "The Beatles", "6:12"),
        Track(8, "Come Together", "The Beatles", "4:09"),
    ))
    private val playlistTrackRefs = MutableStateFlow(emptyList<Pair<Long, Long>>())

    fun getHistory() = history.asStateFlow()

    fun addToHistory(word: String) {
        history.update { old -> listOf(word) + old.filterNot { it.equals(word, true) } }
    }

    suspend fun searchTracks(expression: String): List<Track> {
        delay(300)
        return tracks.value.filter {
            it.trackName.contains(expression, true) || it.artistName.contains(expression, true)
        }
    }

    fun observeTrack(track: Track): Flow<Track?> = flow {
        tracks.update { songs ->
            if (songs.any { it.id == track.id }) songs else songs + track
        }
        emitAll(tracks.map { songs -> songs.find { it.id == track.id } })
    }

    fun getTrackByNameAndArtist(track: Track) = tracks.map { list ->
        list.find { it.trackName == track.trackName && it.artistName == track.artistName }
    }

    fun getFavoriteTracks() = tracks.map { list -> list.filter { it.favorite } }

    fun updateTrackFavoriteStatus(track: Track, isFavorite: Boolean) {
        tracks.update { list ->
            list.map { if (it.id == track.id) it.copy(favorite = isFavorite) else it }
        }
    }

    fun getAllPlaylists() = combine(playlists, tracks, playlistTrackRefs) { lists, songs, refs ->
        lists.map { playlist ->
            playlist.copy(tracks = songs.filter { playlist.id to it.id in refs })
        }
    }

    fun getPlaylist(playlistId: Long) = getAllPlaylists().map { list ->
        list.find { it.id == playlistId }
    }

    fun addNewPlaylist(name: String, description: String, coverImageUri: String?) {
        val playlist = Playlist(nextId.incrementAndGet(), name, description, coverImageUri)
        playlists.update { it + playlist }
    }

    fun deletePlaylistById(id: Long) {
        playlists.update { list -> list.filterNot { it.id == id } }
        playlistTrackRefs.update { refs -> refs.filterNot { it.first == id } }
        refreshPlaylistIds()
    }

    fun addTrackToPlaylist(trackId: Long, playlistId: Long) {
        if (playlists.value.none { it.id == playlistId } || tracks.value.none { it.id == trackId }) return
        val ref = playlistId to trackId
        playlistTrackRefs.update { it - ref + ref }
        refreshPlaylistIds()
    }

    fun removeTrackFromPlaylist(trackId: Long, playlistId: Long) {
        playlistTrackRefs.update { it - (playlistId to trackId) }
        refreshPlaylistIds()
    }

    // playlistId reflects the last selection. The links retain all memberships.
    private fun refreshPlaylistIds() {
        val latest = playlistTrackRefs.value.associate { it.second to it.first }
        tracks.update { list -> list.map { it.copy(playlistId = latest[it.id]) } }
    }
}
