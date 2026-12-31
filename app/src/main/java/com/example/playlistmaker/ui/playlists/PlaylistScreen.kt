package com.example.playlistmaker.ui.playlists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.ui.common.Header
import com.example.playlistmaker.ui.common.TrackListItem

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
        Header(stringResource(R.string.playlist), navigateBack)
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
                Text(stringResource(R.string.track_count, current.tracks.size), color = MaterialTheme.colorScheme.onSurfaceVariant)
                HorizontalDivider(Modifier.padding(top = 12.dp))
            }
            items(current.tracks, key = { it.id }) { track ->
                TrackListItem(
                    track = track,
                    onLongClickLabel = stringResource(R.string.remove_from_playlist),
                    onLongClick = { playlistViewModel.removeTrack(track.id) },
                    onClick = { navigateToTrack(track) },
                )
            }
        }
    }
}
