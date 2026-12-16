package com.example.playlistmaker

import java.io.Serializable

data class Track(
    val id: Int,
    val trackName: String,
    val artistName: String,
    val trackTime: String,
) : Serializable

data class TrackDto(
    val id: Int,
    val trackName: String,
    val artistName: String,
    val trackTimeMillis: Long,
)
