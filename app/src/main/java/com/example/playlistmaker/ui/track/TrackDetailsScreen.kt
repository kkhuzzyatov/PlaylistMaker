package com.example.playlistmaker.ui.track

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.PlaylistAdd
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.ui.common.Header
import com.example.playlistmaker.ui.common.TrackArtwork
import com.example.playlistmaker.ui.common.displayArtist
import com.example.playlistmaker.ui.common.displayTime
import com.example.playlistmaker.ui.common.displayTitle
import com.example.playlistmaker.ui.playlists.PlaylistListItem
import com.example.playlistmaker.ui.playlists.PlaylistsViewModel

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
        TrackArtwork(
            track = current,
            modifier = Modifier.align(Alignment.CenterHorizontally).size(240.dp),
            contentDescription = stringResource(R.string.track_cover),
        )
        Text(current.displayTitle(), style = MaterialTheme.typography.headlineSmall)
        Text(current.displayArtist())
        Text(stringResource(R.string.track_duration, current.displayTime()))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            IconButton(onClick = { model.setFavorite(current, !current.favorite) }) {
                if (current.favorite) {
                    Icon(Icons.Default.Favorite, stringResource(R.string.remove_favorite), tint = Color.Red)
                } else {
                    Icon(Icons.Default.FavoriteBorder, stringResource(R.string.add_favorite))
                }
            }
            IconButton(onClick = { showPlaylists = true }) {
                Icon(Icons.AutoMirrored.Filled.PlaylistAdd, stringResource(R.string.add_to_playlist))
            }
        }
        if (showPlaylists) {
            val playlists by model.playlists.collectAsState(emptyList())
            ModalBottomSheet(onDismissRequest = { showPlaylists = false }) {
                Text(
                    if (playlists.isEmpty()) stringResource(R.string.create_playlist_first) else stringResource(R.string.add_to_playlist),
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
