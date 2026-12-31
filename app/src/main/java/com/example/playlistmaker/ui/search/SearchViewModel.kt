package com.example.playlistmaker.ui.search

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.domain.api.SearchHistoryRepository
import com.example.playlistmaker.domain.api.TracksRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val SEARCH_DEBOUNCE_MS = 500L

sealed class SearchState {
    data object Initial : SearchState()
    data object Searching : SearchState()
    data class Success(val foundList: List<Track>) : SearchState()
    data object Empty : SearchState()
    data object Fail : SearchState()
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
                delay(SEARCH_DEBOUNCE_MS)
            }
            _searchScreenState.value = SearchState.Searching
            try {
                val result = trackRepository.searchTracks(expression)
                _searchScreenState.value = if (result.isNotEmpty()) {
                    SearchState.Success(result)
                } else {
                    SearchState.Empty
                }
                try {
                    historyRepository.addToHistory(expression)
                } catch (_: IOException) {
                    // A local write failure should not replace valid search results.
                }
            } catch (exception: CancellationException) {
                throw exception
            } catch (exception: Exception) {
                _searchScreenState.value = SearchState.Fail
            }
        }
    }

    private fun clearSearch() {
        searchJob?.cancel()
        _searchScreenState.value = SearchState.Initial
    }
}
