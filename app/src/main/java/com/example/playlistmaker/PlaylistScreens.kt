package com.example.playlistmaker

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.domain.Playlist
import com.example.playlistmaker.domain.Track

@Composable
private fun Header(title: String, back: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = back) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
        }
        Text(title, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
fun FavoritesScreen(
    viewModel: PlaylistsViewModel,
    navigateToTrack: (Track) -> Unit,
    back: () -> Unit,
) {
    val favoriteList by viewModel.favoriteList.collectAsState(emptyList())

    Column(Modifier.fillMaxSize()) {
        Header("Избранное", back)
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp)) {
            items(favoriteList, key = { it.id }) { track ->
                TrackListItem(
                    track = track,
                    onLongClick = { viewModel.setFavorite(track, false) },
                    onClick = { navigateToTrack(track) },
                )
                HorizontalDivider(thickness = 0.5.dp)
            }
        }
    }
}

@Composable
private fun PlaylistListItem(playlist: Playlist, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = { PlaylistCover(playlist.coverImageUri, Modifier.size(48.dp)) },
        headlineContent = { Text(playlist.name) },
        supportingContent = { Text("Треков: ${playlist.tracks.size}") },
    )
    HorizontalDivider()
}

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
        topBar = { Header("Плейлисты", back) },
        floatingActionButton = {
            FloatingActionButton(onClick = create) {
                Icon(Icons.Default.Add, "Создать плейлист")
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

@Composable
fun PlaylistScreen(
    modifier: Modifier,
    playlistViewModel: PlaylistViewModel,
    navigateToTrack: (Track) -> Unit,
    navigateBack: () -> Unit,
) {
    val playlist by playlistViewModel.playlist.collectAsState(null)
    val current = playlist
    Column(modifier.fillMaxSize()) {
        Header("Плейлист", navigateBack)
        if (current == null) return@Column
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    PlaylistCover(current.coverImageUri, Modifier.size(205.dp))
                }
            }
            item { Text(current.name, style = MaterialTheme.typography.headlineSmall) }
            if (current.description.isNotBlank()) {
                item { Text(current.description, style = MaterialTheme.typography.bodyLarge) }
            }
            item {
                Text("Треков: ${current.tracks.size}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider(Modifier.padding(top = 12.dp))
            }
            items(current.tracks, key = { it.id }) { track ->
                TrackListItem(track) { navigateToTrack(track) }
            }
        }
    }
}

@Composable
fun NewPlaylistScreen(model: NewPlaylistViewModel, back: () -> Unit) {
    val cover by model.coverImageUri.collectAsState()
    val state by model.saveState.collectAsState()
    val saving = state == NewPlaylistViewModel.SaveState.Saving
    LaunchedEffect(state) {
        if (state == NewPlaylistViewModel.SaveState.Saved) back()
    }
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Header("Новый плейлист", back)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CoverPicker(cover, !saving, model::setCoverImageUri)
        }
        if (state == NewPlaylistViewModel.SaveState.Error) {
            Text(stringResource(R.string.playlist_save_failed), color = MaterialTheme.colorScheme.error)
        }
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(),
            label = { Text("Название") }, singleLine = true)
        OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth(),
            label = { Text("Описание") }, maxLines = 5)
        Button(
            enabled = name.isNotBlank() && !saving,
            modifier = Modifier.fillMaxWidth(),
            onClick = { model.createNewPlaylist(name, description) },
        ) { Text("Сохранить") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackDetailsScreen(track: Track?, model: PlaylistsViewModel, back: () -> Unit) {
    var showPlaylists by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Header(stringResource(R.string.track_details), back)
        if (track == null) {
            Text(stringResource(R.string.track_not_found))
            return@Column
        }
        val stored by remember(track) { model.observeTrack(track) }.collectAsState(null)
        val current = stored ?: return@Column
        Text(current.trackName, style = MaterialTheme.typography.headlineSmall)
        Text(current.artistName)
        Text(stringResource(R.string.track_duration, current.trackTime))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            IconButton(onClick = { model.setFavorite(current, !current.favorite) }) {
                if (current.favorite) {
                    Icon(Icons.Default.Favorite, "Убрать из избранного", tint = Color.Red)
                } else {
                    Icon(Icons.Default.FavoriteBorder, "Добавить в избранное")
                }
            }
            IconButton(onClick = { showPlaylists = true }) {
                Icon(Icons.Default.PlaylistAdd, "Добавить в плейлист")
            }
        }
        if (showPlaylists) {
            val playlists by model.playlists.collectAsState(emptyList())
            ModalBottomSheet(onDismissRequest = { showPlaylists = false }) {
                Text(
                    if (playlists.isEmpty()) "Сначала создайте плейлист" else "Добавить в плейлист",
                    Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge,
                )
                LazyColumn {
                    items(playlists, key = { it.id }) { playlist ->
                        PlaylistListItem(playlist) {
                            model.addTrackToPlaylist(current, playlist.id)
                            showPlaylists = false
                        }
                    }
                }
            }
        }
    }
}
