package com.example.playlistmaker.domain.api

import kotlinx.coroutines.flow.Flow

interface SearchHistoryRepository {
    fun getHistory(): Flow<List<String>>
    fun addToHistory(word: String)
}
