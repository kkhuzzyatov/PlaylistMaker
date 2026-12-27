package com.example.playlistmaker.data

import com.example.playlistmaker.domain.Track
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.*
import okhttp3.HttpUrl.Companion.toHttpUrl
import java.io.IOException
import java.util.Locale
import java.util.UUID
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

fun interface TrackSearch {
    suspend fun search(term: String): List<Track>
}

class ITunesSearch(private val client: OkHttpClient) : TrackSearch {
    internal fun request(term: String): Request {
        val url = "https://itunes.apple.com/search".toHttpUrl().newBuilder()
            .addQueryParameter("term", term)
            .addQueryParameter("entity", "song")
            .addQueryParameter("media", "music")
            .build()
        return Request.Builder().url(url).build()
    }

    override suspend fun search(term: String): List<Track> = suspendCancellableCoroutine { result ->
        val call = client.newCall(request(term))
        result.invokeOnCancellation { call.cancel() }
        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) = result.resumeWithException(e)

            override fun onResponse(call: Call, response: Response) {
                val tracks = runCatching {
                    response.use {
                        if (!it.isSuccessful) throw IOException("HTTP ${it.code}")
                        parseTracks(it.body?.string().orEmpty())
                    }
                }
                result.resumeWith(tracks)
            }
        })
    }
}

private fun JsonObject.field(key: String) = get(key)?.takeIf { it.isJsonPrimitive }?.asJsonPrimitive
private fun JsonObject.text(key: String) = field(key)?.takeIf { it.isString }
    ?.asString?.trim()?.takeIf { it.isNotEmpty() }

internal fun parseTracks(json: String): List<Track> {
    val root = JsonParser.parseString(json)
    if (!root.isJsonObject) throw IOException("Invalid response")
    val rows = root.asJsonObject.get("results")
    if (rows == null || !rows.isJsonArray) throw IOException("Missing results")
    return rows.asJsonArray.mapNotNull { item ->
        if (!item.isJsonObject) return@mapNotNull null
        val row = item.asJsonObject
        val title = row.text("trackName")
        val artist = row.text("artistName")
        val id = row.field("trackId")?.asString?.toLongOrNull()?.takeIf { it > 0 }
        if (id == null && title == null && artist == null) return@mapNotNull null
        val millis = row.field("trackTimeMillis")?.asString?.toLongOrNull()?.takeIf { it >= 0 }
        val duration = millis?.let {
            String.format(Locale.ROOT, "%02d:%02d", it / 60000, it / 1000 % 60)
        } ?: "--:--"
        // Reserve negative IDs for records without an iTunes identifier.
        val fallback = "$title\u0000$artist\u0000$duration"
        Track(
            id = id ?: (UUID.nameUUIDFromBytes(fallback.toByteArray()).mostSignificantBits or Long.MIN_VALUE),
            trackName = title ?: "Без названия",
            artistName = artist ?: "Неизвестный исполнитель",
            trackTime = duration,
            artworkUrl = row.text("artworkUrl100")?.takeIf { it.startsWith("https://") }.orEmpty(),
        )
    }.distinctBy { it.id }
}
