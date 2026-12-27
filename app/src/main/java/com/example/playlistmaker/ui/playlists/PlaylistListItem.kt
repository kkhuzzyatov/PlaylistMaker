package com.example.playlistmaker.ui.playlists

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.Playlist

@Composable
internal fun PlaylistListItem(playlist: Playlist, onClick: () -> Unit) {
    ListItem(
        modifier = Modifier.clickable(onClick = onClick),
        leadingContent = { PlaylistCover(playlist.coverImageUri, Modifier.size(48.dp)) },
        headlineContent = { Text(playlist.name) },
        supportingContent = { Text(stringResource(R.string.track_count, playlist.tracks.size)) },
    )
    HorizontalDivider()
}
