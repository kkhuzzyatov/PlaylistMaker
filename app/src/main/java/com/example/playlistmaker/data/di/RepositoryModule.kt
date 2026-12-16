package com.example.playlistmaker.data.di

import com.example.playlistmaker.TracksRepository
import com.example.playlistmaker.TracksRepositoryImpl
import org.koin.dsl.module

val repositoryModule = module {
    factory<TracksRepository> {
        TracksRepositoryImpl()
    }
}
