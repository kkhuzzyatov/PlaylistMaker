package com.example.playlistmaker

import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val HeaderBlue = Color(0xFF3772E7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PlaylistMakerScreen() }
    }
}

@Composable
private fun PlaylistMakerScreen() {
    val context = LocalContext.current
    val items = listOf(
        NavigationItem("Поиск", Icons.Filled.Search, SearchActivity::class.java),
        NavigationItem("Плейлисты", Icons.Filled.MusicNote),
        NavigationItem("Избранное", Icons.Filled.Favorite),
        NavigationItem("Настройки", Icons.Filled.Settings, SettingsActivity::class.java),
    )

    Column(Modifier.fillMaxSize().background(HeaderBlue)) {
        Box(
            modifier = Modifier.fillMaxWidth().weight(0.22f).padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Text("Playlist maker", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
        Column(
            modifier = Modifier.fillMaxWidth().weight(0.78f)
                .background(Color.White, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Top,
        ) {
            items.forEachIndexed { index, item ->
                Row(
                    modifier = Modifier.fillMaxWidth().height(64.dp)
                        .clickable {
                            item.activityClass?.let { activityClass ->
                                context.startActivity(Intent(context, activityClass))
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(item.icon, contentDescription = null, tint = Color.Black, modifier = Modifier.size(24.dp))
                    Text(item.label, color = Color.Black, fontSize = 16.sp, modifier = Modifier.padding(start = 16.dp).weight(1f))
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(24.dp))
                }
                if (index < items.lastIndex) Spacer(Modifier.height(8.dp))
            }
        }
    }
}

private data class NavigationItem(
    val label: String,
    val icon: ImageVector,
    val activityClass: Class<out ComponentActivity>? = null,
)
