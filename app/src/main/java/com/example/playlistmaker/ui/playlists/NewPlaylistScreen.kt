package com.example.playlistmaker.ui.playlists

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.playlistmaker.R
import com.example.playlistmaker.ui.common.Header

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
        Header(stringResource(R.string.new_playlist), back)
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CoverPicker(cover, !saving, model::setCoverImageUri)
        }
        if (state == NewPlaylistViewModel.SaveState.Error) {
            Text(stringResource(R.string.playlist_save_failed), color = MaterialTheme.colorScheme.error)
        }
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.playlist_name)) }, singleLine = true)
        OutlinedTextField(description, { description = it }, Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.description)) }, maxLines = 5)
        Button(
            enabled = name.isNotBlank() && !saving,
            modifier = Modifier.fillMaxWidth(),
            onClick = { model.createNewPlaylist(name, description) },
        ) { Text(stringResource(R.string.save)) }
    }
}
