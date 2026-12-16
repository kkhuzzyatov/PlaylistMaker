package com.example.playlistmaker

import android.app.Application

class MyApplication : Application() {
    private val tracksRepository: TracksRepository by lazy { TracksRepositoryImpl() }

    fun getTracksRepository(): TracksRepository = tracksRepository
}
