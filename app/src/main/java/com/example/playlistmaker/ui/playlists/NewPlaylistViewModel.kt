package com.example.playlistmaker.ui.playlists

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.playlistmaker.domain.api.PlaylistsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NewPlaylistViewModel(private val playlists: PlaylistsRepository) : ViewModel() {
    enum class SaveState { Idle, Saving, Saved, Error }

    private val cover = MutableStateFlow<String?>(null)
    val coverImageUri = cover.asStateFlow()
    private val state = MutableStateFlow(SaveState.Idle)
    val saveState = state.asStateFlow()

    fun setCoverImageUri(uri: String?) {
        cover.value = uri
        state.value = SaveState.Idle
    }

    fun createNewPlaylist(name: String, description: String) {
        if (name.isBlank() || state.value == SaveState.Saving || state.value == SaveState.Saved) return
        state.value = SaveState.Saving
        viewModelScope.launch {
            try {
                playlists.addNewPlaylist(name.trim(), description.trim(), cover.value)
                state.value = SaveState.Saved
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                state.value = SaveState.Error
            }
        }
    }
}
