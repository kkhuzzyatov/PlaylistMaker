package com.example.playlistmaker.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class ThemePreferences(private val store: DataStore<Preferences>) {
    private val key = booleanPreferencesKey("dark_theme")
    val isDark = store.readableData.map { it[key] ?: false }.distinctUntilChanged()

    suspend fun setDark(enabled: Boolean) {
        store.edit { it[key] = enabled }
    }
}
