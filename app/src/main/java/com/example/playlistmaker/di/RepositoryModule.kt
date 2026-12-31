package com.example.playlistmaker.di

import androidx.room.Room
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.ui.track.TrackDetailsViewModel
import com.example.playlistmaker.data.db.AppDatabase
import com.example.playlistmaker.data.preferences.*
import org.koin.android.ext.koin.androidContext
import com.example.playlistmaker.ui.playlists.NewPlaylistViewModel
import com.example.playlistmaker.ui.playlists.PlaylistViewModel
import com.example.playlistmaker.ui.playlists.PlaylistsViewModel
import com.example.playlistmaker.ui.search.SearchViewModel
import com.example.playlistmaker.data.*
import com.example.playlistmaker.domain.api.*
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val repositoryModule = module {
    single { Room.databaseBuilder(androidContext(), AppDatabase::class.java, "playlist.db").build() }
    single { androidContext().preferences }
    single { SearchHistoryPreferences(get()) }
    single { ThemePreferences(get()) }
    single<NetworkClient> { ITunesSearch(okhttp3.OkHttpClient()) }
    single<TracksRepository> { TracksRepositoryImpl(get(), get()) }
    single { PlaylistCoverStore(androidContext()) }
    single<PlaylistsRepository> { PlaylistsRepositoryImpl(get(), get()) }
    viewModel { NewPlaylistViewModel(get()) }
    single<SearchHistoryRepository> { SearchHistoryRepositoryImpl(get()) }
    viewModel { (playlistId: Long) -> PlaylistViewModel(get(), get(), playlistId) }
    viewModel { (track: Track) -> TrackDetailsViewModel(track, get(), get()) }
    viewModel { PlaylistsViewModel(get(), get()) }
    viewModel { SearchViewModel(get(), get()) }
}
