package com.example.playlistmaker

import android.app.Application
import com.example.playlistmaker.data.di.repositoryModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.context.startKoin

class MyApplication : Application(), KoinComponent {
    private val repository: TracksRepository by inject()

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@MyApplication)
            modules(repositoryModule)
        }
    }

    fun getTracksRepository(): TracksRepository = repository
}
