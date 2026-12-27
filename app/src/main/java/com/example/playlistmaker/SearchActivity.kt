package com.example.playlistmaker

import com.example.playlistmaker.domain.Track
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Button
import coil.compose.AsyncImage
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SearchScreen(
    searchViewModel: SearchViewModel,
    navigateToDetailScreen: (Track) -> Unit,
    navigateBack: () -> Unit,
) {
    val screenState by searchViewModel.searchScreenState.collectAsState()
    val text = searchViewModel.query
    val history by searchViewModel.history.collectAsState(emptyList())
    val focusManager = LocalFocusManager.current

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = navigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
            }
            Text(stringResource(R.string.search_title), fontSize = 22.sp, color = MaterialTheme.colorScheme.onSurface)
        }
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = TextFieldDefaults.colors(
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
            ),
            value = text,
            onValueChange = { searchViewModel.searchTracks(it, debounce = true) },
            placeholder = { Text(stringResource(R.string.search_tracks_placeholder), fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            leadingIcon = {
                IconButton(onClick = {
                    searchViewModel.searchTracks(text)
                    focusManager.clearFocus()
                }) {
                    Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.search_icon), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            trailingIcon = {
                if (text.isNotEmpty()) {
                    IconButton(onClick = {
                        focusManager.clearFocus()
                        searchViewModel.searchTracks("")
                    }) {
                        Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.clear_search), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                searchViewModel.searchTracks(text)
                focusManager.clearFocus()
            }),
        )
        if (text.isBlank()) {
            LazyColumn {
                item { Text("История поиска", Modifier.padding(vertical = 16.dp), fontSize = 18.sp) }
                items(history) { word ->
                    Text(word, Modifier.fillMaxWidth().clickable {
                        focusManager.clearFocus()
                        searchViewModel.searchTracks(word)
                    }.padding(vertical = 14.dp))
                }
            }
        }
        SearchResults(
            screenState = screenState,
            modifier = Modifier.padding(top = 16.dp),
            onTrackClick = navigateToDetailScreen,
            retry = { searchViewModel.searchTracks(text) },
        )
    }
}

@Composable
private fun SearchResults(
    screenState: SearchState,
    modifier: Modifier = Modifier,
    onTrackClick: (Track) -> Unit,
    retry: () -> Unit,
) {
    when (screenState) {
        SearchState.Initial -> Unit
        SearchState.Searching -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is SearchState.Success -> LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(screenState.foundList, key = { it.id }) { track ->
                TrackListItem(track = track, onClick = { onTrackClick(track) })
            }
        }
        SearchState.Empty -> InformerState(modifier)
        SearchState.Fail -> InformerState(modifier, retry)
    }
}

@Composable
private fun InformerState(modifier: Modifier, retry: (() -> Unit)? = null) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            if (retry == null) Icons.Default.Search else Icons.Default.CloudOff,
            contentDescription = null,
            modifier = Modifier.size(96.dp),
            tint = Color(0xFFAEAFB4),
        )
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(if (retry == null) R.string.no_tracks_found else R.string.server_error),
            fontSize = 18.sp,
            textAlign = TextAlign.Center,
        )
        if (retry != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = retry) { Text(stringResource(R.string.retry)) }
        }
    }
}

@Composable
fun TrackListItem(
    track: Track,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
                onLongClickLabel = if (onLongClick != null) "Убрать из избранного" else null,
            )
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(4.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.MusicNote, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            AsyncImage(
                model = track.artworkUrl.ifBlank { null },
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(track.trackName, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(track.artistName, modifier = Modifier.weight(1f, fill = false), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(" • ${track.trackTime}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = stringResource(R.string.track_details), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
