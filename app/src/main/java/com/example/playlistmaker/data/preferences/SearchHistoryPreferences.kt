package com.example.playlistmaker.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import kotlinx.coroutines.flow.*
import java.io.IOException

val Context.preferences by preferencesDataStore(name = "playlist_maker")

internal val DataStore<Preferences>.readableData
    get() = data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }

class SearchHistoryPreferences(private val dataStore: DataStore<Preferences>) {
    private val key = stringPreferencesKey("history")
    private val gson = Gson()

    private fun read(values: Preferences): List<String> {
        val json = values[key] ?: return emptyList()
        return gson.fromJson(json, Array<String>::class.java)?.toList().orEmpty()
    }

    val entries = dataStore.readableData.map(::read).distinctUntilChanged()

    suspend fun getEntries(): List<String> = entries.first()

    suspend fun addEntry(word: String) {
        val query = word.trim()
        if (query.isEmpty()) return
        dataStore.edit { values ->
            val previous = read(values).filterNot { it.equals(query, ignoreCase = true) }
            values[key] = gson.toJson((listOf(query) + previous).take(MAX_ENTRIES))
        }
    }

    private companion object {
        const val MAX_ENTRIES = 10
    }
}
