package com.example.playlistmaker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SearchState {
    data object Initial : SearchState()
    data object Searching : SearchState()
    data class Success(val foundList: List<Track>) : SearchState()
    data class Fail(val error: String) : SearchState()
}

class SearchViewModel(private val trackRepository: TracksRepository) : ViewModel() {
    private val _searchScreenState = MutableStateFlow<SearchState>(SearchState.Initial)
    val searchScreenState = _searchScreenState.asStateFlow()
    private var searchJob: Job? = null

    fun searchTracks(query: String) {
        val expression = query.trim()
        if (expression.isEmpty()) {
            clearSearch()
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _searchScreenState.value = SearchState.Searching
            try {
                val result = trackRepository.searchTracksContains(expression)
                _searchScreenState.value = if (result.isNotEmpty()) {
                    SearchState.Success(result)
                } else {
                    SearchState.Fail("no_tracks_found")
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _searchScreenState.value = SearchState.Fail("Ошибка при поиске: ${exception.message ?: "неизвестная ошибка"}")
            }
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _searchScreenState.value = SearchState.Initial
    }

    companion object {
        fun getViewModelFactory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyApplication
                SearchViewModel(application.getTracksRepository())
            }
        }
    }
}
