package com.example.playlistmaker

import androidx.lifecycle.ViewModel
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.api.SearchHistoryRepository
import com.example.playlistmaker.domain.api.TracksRepository
import kotlinx.coroutines.delay
import androidx.compose.runtime.*
import androidx.lifecycle.viewModelScope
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

class SearchViewModel(
    private val trackRepository: TracksRepository,
    private val historyRepository: SearchHistoryRepository,
) : ViewModel() {
    val history = historyRepository.getHistory()
    var query by mutableStateOf("")
        private set

    private val _searchScreenState = MutableStateFlow<SearchState>(SearchState.Initial)
    val searchScreenState = _searchScreenState.asStateFlow()
    private var searchJob: Job? = null

    fun searchTracks(query: String, debounce: Boolean = false) {
        this.query = query
        val expression = query.trim()
        if (expression.isEmpty()) {
            clearSearch()
            return
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (debounce) {
                _searchScreenState.value = SearchState.Initial
                delay(500)
            }
            _searchScreenState.value = SearchState.Searching
            try {
                val result = trackRepository.searchTracks(expression)
                historyRepository.addToHistory(expression)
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

    private fun clearSearch() {
        searchJob?.cancel()
        _searchScreenState.value = SearchState.Initial
    }
}
