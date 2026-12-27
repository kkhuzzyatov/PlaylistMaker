package com.example.playlistmaker

import com.example.playlistmaker.data.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import java.io.IOException

class ITunesSearchTest {
    @Test
    fun encodesTermAsOneParameter() {
        val api = ITunesSearch(OkHttpClient())
        listOf("A", "42", "  А & B + %?# /  ", "длинный ".repeat(500)).forEach { term ->
            val url = api.request(term).url
            assertEquals(term, url.queryParameter("term"))
            assertEquals("song", url.queryParameter("entity"))
            assertEquals(3, url.querySize)
        }
    }

    @Test
    fun toleratesPartialAndDuplicateRows() {
        val rows = parseTracks("""{"results":[null,{},42,
            {"trackId":15,"artistName":null,"trackName":{},"trackTimeMillis":-1},
            {"trackId":15},{"trackName":"X","trackTimeMillis":"125000","artworkUrl100":[]}
        ]}""")
        assertEquals(2, rows.size)
        assertEquals("--:--", rows.first().trackTime)
        assertEquals("Без названия", rows.first().trackName)
        assertEquals("Неизвестный исполнитель", rows.first().artistName)
        assertEquals("02:05", rows.last().trackTime)
        assertTrue(rows.last().artworkUrl.isEmpty())
        assertTrue(parseTracks("""{"results":[]}""").isEmpty())
    }

    @Test
    fun retriesFailedRequestAndKeepsRemoteTrackInPlaylist() = runBlocking {
        val terms = mutableListOf<String?>()
        val client = OkHttpClient.Builder().addInterceptor { chain ->
            terms.add(chain.request().url.queryParameter("term"))
            Response.Builder().request(chain.request()).protocol(Protocol.HTTP_1_1)
                .code(if (terms.size == 1) 503 else 200).message("test")
                .body("""{"results":[{"trackId":12345678901,"trackName":"Song",
                    "artworkUrl100":"https://example.com/art.jpg"}]}""".toResponseBody()).build()
        }.build()
        val db = DatabaseMock()
        val repo = TracksRepositoryImpl(db, ITunesSearch(client))
        val error = runCatching { repo.searchTracks("Song") }.exceptionOrNull()
        assertTrue(error is IOException)
        val song = repo.searchTracks("Song").single()
        assertEquals(listOf("Song", "Song"), terms)
        assertEquals("https://example.com/art.jpg", song.artworkUrl)
        repo.observeTrack(song).first()
        repo.updateTrackFavoriteStatus(song, true)
        repo.addTrackToPlaylist(song.id, 1)
        val saved = db.getPlaylist(1).first()!!.tracks.single()
        assertEquals(12345678901L, saved.id)
        assertTrue(saved.favorite)
        assertEquals(saved, repo.observeTrack(song).first())
    }
}
