package com.example.playlistmaker.data

import com.example.playlistmaker.domain.api.SearchHistoryRepository
import kotlinx.coroutines.flow.Flow

class SearchHistoryRepositoryImpl(private val database: DatabaseMock) : SearchHistoryRepository {
    override fun getHistory(): Flow<List<String>> =
        database.getHistory()

    override fun addToHistory(word: String) =
        database.addToHistory(word)
}
