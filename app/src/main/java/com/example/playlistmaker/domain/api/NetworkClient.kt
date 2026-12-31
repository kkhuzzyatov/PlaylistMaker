package com.example.playlistmaker.domain.api

import com.example.playlistmaker.domain.Track

fun interface NetworkClient {
    suspend fun search(term: String): List<Track>
}
