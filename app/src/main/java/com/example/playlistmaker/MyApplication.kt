package com.example.playlistmaker

import android.app.Application

class MyApplication : Application() {
    private val repository: TracksRepository by lazy { TracksRepositoryImpl() }

    fun getTracksRepository(): TracksRepository = repository
}
