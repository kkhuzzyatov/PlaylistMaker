package com.example.playlistmaker.ui.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.domain.Track
import com.example.playlistmaker.ui.common.Header
import com.example.playlistmaker.ui.common.TrackListItem

@Composable
fun FavoritesScreen(
    favoriteList: List<Track>,
    onRemoveFromFavorites: (Track) -> Unit,
    navigateToTrack: (Track) -> Unit,
    back: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Header(stringResource(R.string.favorites), back)
        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp)) {
            items(favoriteList, key = { it.id }) { track ->
                TrackListItem(
                    track = track,
                    onLongClickLabel = stringResource(R.string.remove_favorite),
                    onLongClick = { onRemoveFromFavorites(track) },
                    onClick = { navigateToTrack(track) },
                )
                HorizontalDivider(thickness = 0.5.dp)
            }
        }
    }
}
