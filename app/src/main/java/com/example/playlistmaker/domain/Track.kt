package com.example.playlistmaker.domain

data class Track(
    val id: Long,
    val trackName: String,
    val artistName: String,
    val trackTime: String,
    val artworkUrl: String = "",
    val favorite: Boolean = false,
    val playlistId: Long? = null,
)
