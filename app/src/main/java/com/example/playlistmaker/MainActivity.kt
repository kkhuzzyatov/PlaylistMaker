package com.example.playlistmaker

import android.os.Bundle
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import androidx.core.view.WindowCompat
import com.example.playlistmaker.data.preferences.ThemePreferences
import kotlinx.coroutines.launch
import org.koin.android.ext.android.inject
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import org.koin.androidx.viewmodel.ext.android.viewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.rememberNavController
import com.google.gson.Gson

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

@Composable
fun MainScreen(
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onPlaylistsClick: () -> Unit,
    onFavoritesClick: () -> Unit,
) {
    val items = listOf(
        NavigationItem("Поиск", Icons.Filled.Search, onSearchClick),
        NavigationItem("Плейлисты", Icons.Filled.MusicNote, onPlaylistsClick),
        NavigationItem("Избранное", Icons.Filled.Favorite, onFavoritesClick),
        NavigationItem("Настройки", Icons.Filled.Settings, onSettingsClick),
    )

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primaryContainer)) {
        Box(
            modifier = Modifier.fillMaxWidth().weight(0.22f).padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text("Playlist maker", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Column(
            modifier = Modifier.fillMaxWidth().weight(0.78f)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Top,
        ) {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(64.dp)
                        .clickable {
                            item.onClick()
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(item.icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(24.dp))
                    Text(item.label, color = MaterialTheme.colorScheme.onSurface, fontSize = 16.sp, modifier = Modifier.padding(start = 16.dp).weight(1f))
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
                }
                if (index < items.lastIndex) Spacer(Modifier.height(8.dp))
            }
        }
    }
}

private data class NavigationItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit,
)
