package com.example.playlistmaker

import kotlinx.coroutines.delay

interface TracksRepository {
    suspend fun searchTracksContains(expression: String): List<Track>
}

class TracksRepositoryImpl : TracksRepository {
    private val tracksDto = listOf(
        TrackDto(1, "Yesterday (Remastered 2009)", "The Beatles", 125_000L),
        TrackDto(2, "Here Comes The Sun (Remastered)", "The Beatles", 187_000L),
        TrackDto(3, "No Reply", "The Beatles", 152_000L),
        TrackDto(4, "Let It Be", "The Beatles", 243_000L),
        TrackDto(5, "Girl", "The Beatles", 138_000L),
        TrackDto(6, "Michelle", "The Beatles", 167_000L),
        TrackDto(7, "Eleanor Rigby", "The Beatles", 198_000L),
        TrackDto(8, "Come Together", "The Beatles", 259_000L),
    )

    override suspend fun searchTracksContains(expression: String): List<Track> {
        delay(3_000)
        return tracksDto
            .filter { it.trackName.contains(expression, ignoreCase = true) || it.artistName.contains(expression, ignoreCase = true) }
            .map { dto ->
                val totalSeconds = dto.trackTimeMillis / 1_000
                Track(
                    id = dto.id,
                    trackName = dto.trackName,
                    artistName = dto.artistName,
                    trackTime = "%02d:%02d".format(totalSeconds / 60, totalSeconds % 60),
                )
            }
    }
}
