package com.example.playlistmaker

import com.example.playlistmaker.domain.Track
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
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
            Text(stringResource(R.string.search_title), fontSize = 22.sp, color = Color.Black)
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
            placeholder = { Text(stringResource(R.string.search_tracks_placeholder), fontSize = 16.sp, color = Color.Gray) },
            leadingIcon = {
                IconButton(onClick = {
                    searchViewModel.searchTracks(text)
                    focusManager.clearFocus()
                }) {
                    Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.search_icon), tint = Color.Gray)
                }
            },
            trailingIcon = {
                if (text.isNotEmpty()) {
                    IconButton(onClick = {
                        searchViewModel.searchTracks("")
                    }) {
                        Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.clear_search), tint = Color.Gray)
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
        )
    }
}

@Composable
private fun SearchResults(
    screenState: SearchState,
    modifier: Modifier = Modifier,
    onTrackClick: (Track) -> Unit,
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
        is SearchState.Fail -> InformerState(
            titleText = if (screenState.error == "no_tracks_found") stringResource(R.string.no_tracks_found) else screenState.error,
            subtitleText = if (screenState.error == "no_tracks_found") null else stringResource(R.string.check_connection),
            modifier = modifier,
        )
    }
}

@Composable
private fun InformerState(titleText: String, subtitleText: String? = null, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(titleText, fontSize = 18.sp, color = Color.Black, textAlign = TextAlign.Center)
        subtitleText?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun TrackListItem(track: Track, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(android.R.drawable.ic_menu_gallery), contentDescription = null, modifier = Modifier.size(48.dp), tint = Color.LightGray)
        Spacer(Modifier.width(8.dp))
        Column(Modifier.weight(1f)) {
            Text(track.trackName, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = Color.Black)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(track.artistName, fontSize = 12.sp, color = Color.Gray, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(" • ${track.trackTime}", fontSize = 12.sp, color = Color.Gray)
            }
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = stringResource(R.string.track_details), tint = Color.Gray)
    }
}

@Composable
fun TrackDetailsScreen(track: Track?, navigateBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        IconButton(onClick = navigateBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
        }
        if (track == null) {
            Text(stringResource(R.string.track_not_found), fontSize = 18.sp)
        } else {
            Text(track.trackName, fontSize = 24.sp, color = Color.Black)
            Text(track.artistName, modifier = Modifier.padding(top = 8.dp), fontSize = 18.sp, color = Color.Gray)
            Text(stringResource(R.string.track_duration, track.trackTime), modifier = Modifier.padding(top = 16.dp), fontSize = 16.sp)
        }
    }
}
