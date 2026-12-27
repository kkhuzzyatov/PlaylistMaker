package com.example.playlistmaker

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.example.playlistmaker.data.preferences.SearchHistoryPreferences
import com.example.playlistmaker.data.preferences.ThemePreferences
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class PreferencesTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun keepsLatestTenUniqueQueriesAndThemeAfterReopening() = runBlocking {
        val file = folder.root.resolve("test.preferences_pb")
        suspend fun withStore(block: suspend (SearchHistoryPreferences, ThemePreferences) -> Unit) {
            val job = SupervisorJob()
            val store = PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }
            try {
                block(SearchHistoryPreferences(store), ThemePreferences(store))
            } finally {
                job.cancelAndJoin()
            }
        }
        withStore { history, theme ->
            assertFalse(theme.isDark.first())
            history.addEntry("  ")
            assertTrue(history.getEntries().isEmpty())
            history.addEntry("A, B")
            assertEquals(listOf("A, B"), history.getEntries())
            repeat(12) { history.addEntry("Q$it") }
            history.addEntry(" q4 ")
            history.addEntry("A, B")
            theme.setDark(true)
        }
        withStore { history, theme ->
            assertTrue(theme.isDark.first())
            assertEquals(
                listOf("A, B", "q4", "Q11", "Q10", "Q9", "Q8", "Q7", "Q6", "Q5", "Q3"),
                history.getEntries(),
            )
        }
    }
}
