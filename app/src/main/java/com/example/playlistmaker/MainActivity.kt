package com.example.playlistmaker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.rememberNavController
import com.example.playlistmaker.data.preferences.ThemePreferences
import com.example.playlistmaker.ui.navigation.PlaylistHost
import com.example.playlistmaker.ui.playlists.PlaylistsViewModel
import com.example.playlistmaker.ui.search.SearchViewModel
import com.google.gson.Gson
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

private val HeaderBlue = Color(0xFF3772E7)

class MainActivity : ComponentActivity() {
    private val theme: ThemePreferences by inject()
    private val searchViewModel: SearchViewModel by viewModel()

    private val playlistsViewModel: PlaylistsViewModel by viewModel()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val storedTheme by theme.isDark.collectAsState(initial = null)
            val dark = storedTheme ?: return@setContent
            androidx.compose.runtime.SideEffect {
                val bars = WindowCompat.getInsetsController(window, window.decorView)
                bars.isAppearanceLightStatusBars = !dark
                bars.isAppearanceLightNavigationBars = !dark
            }
            MaterialTheme(colorScheme = if (dark) darkColorScheme() else lightColorScheme(primaryContainer = HeaderBlue)) {
                Surface(Modifier.fillMaxSize()) {
                    PlaylistHost(
                        navController = rememberNavController(),
                        gson = remember { Gson() },
                        searchViewModel = searchViewModel,
                        playlistsViewModel = playlistsViewModel,
                        dark = dark,
                        changeTheme = { enabled -> lifecycleScope.launch { theme.setDark(enabled) } },
                    )
                }
            }
        }
    }
}
