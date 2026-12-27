package com.example.playlistmaker.data.di

import com.example.playlistmaker.PlaylistsViewModel
import com.example.playlistmaker.SearchViewModel
import com.example.playlistmaker.data.*
import com.example.playlistmaker.domain.api.*
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val repositoryModule = module {
    single { DatabaseMock() }
    single<TracksRepository> { TracksRepositoryImpl(get()) }
    single<PlaylistsRepository> { PlaylistsRepositoryImpl(get()) }
    single<SearchHistoryRepository> { SearchHistoryRepositoryImpl(get()) }
    viewModel { PlaylistsViewModel(get(), get()) }
    viewModel { SearchViewModel(get(), get()) }
}
