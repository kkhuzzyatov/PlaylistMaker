package com.example.playlistmaker.ui.playlists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.ui.common.Header

@Composable
fun PlaylistsScreen(
    model: PlaylistsViewModel,
    create: () -> Unit,
    navigateToPlaylist: (Long) -> Unit,
    back: () -> Unit,
) {
    val playlists by model.playlists.collectAsState(emptyList())
    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = { Header(stringResource(R.string.playlists), back) },
        floatingActionButton = {
            FloatingActionButton(onClick = create) {
                Icon(Icons.Default.Add, stringResource(R.string.create_playlist))
            }
        },
    ) { padding ->
        LazyColumn(Modifier.padding(padding), contentPadding = PaddingValues(bottom = 88.dp)) {
            items(playlists, key = { it.id }) { playlist ->
                PlaylistListItem(playlist) { navigateToPlaylist(playlist.id) }
            }
        }
    }
}
