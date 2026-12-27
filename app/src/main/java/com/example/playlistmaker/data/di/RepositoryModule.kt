package com.example.playlistmaker.data.di

import com.example.playlistmaker.PlaylistViewModel
import com.example.playlistmaker.PlaylistsViewModel
import com.example.playlistmaker.SearchViewModel
import com.example.playlistmaker.data.*
import com.example.playlistmaker.domain.api.*
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val repositoryModule = module {
    single { DatabaseMock() }
    single<TrackSearch> { ITunesSearch(okhttp3.OkHttpClient()) }
    single<TracksRepository> { TracksRepositoryImpl(get(), get()) }
    single<PlaylistsRepository> { PlaylistsRepositoryImpl(get()) }
    single<SearchHistoryRepository> { SearchHistoryRepositoryImpl(get()) }
    viewModel { (playlistId: Long) -> PlaylistViewModel(get(), playlistId) }
    viewModel { PlaylistsViewModel(get(), get()) }
    viewModel { SearchViewModel(get(), get()) }
}
