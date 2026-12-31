package com.example.playlistmaker.ui.playlists

import android.Manifest
import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.playlistmaker.R

@Composable
fun PlaylistCover(uri: String?, modifier: Modifier, editable: Boolean = false) {
    Box(
        modifier.clip(RoundedCornerShape(if (editable) 16.dp else 8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        val loaded = remember(uri) { mutableStateOf(false) }
        if (!loaded.value) {
            Icon(
                if (editable) Icons.Default.AddAPhoto else Icons.Default.MusicNote,
                contentDescription = if (editable) stringResource(R.string.select_image) else null,
                modifier = Modifier.fillMaxSize(0.45f),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (uri != null) {
            AsyncImage(
                model = uri,
                contentDescription = stringResource(R.string.playlist_cover),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onSuccess = { loaded.value = true },
                onError = { loaded.value = false },
            )
        }
    }
}

@Composable
fun CoverPicker(uri: String?, enabled: Boolean, onSelected: (String) -> Unit) {
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { onSelected(it.toString()) }
        }
    }
    val fallback = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { selected ->
        selected?.let { onSelected(it.toString()) }
    }

    fun openGallery() {
        try {
            picker.launch(Intent(Intent.ACTION_PICK).setType("image/*"))
        } catch (_: ActivityNotFoundException) {
            try {
                fallback.launch("image/*")
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, R.string.picker_unavailable, Toast.LENGTH_LONG).show()
            }
        }
    }

    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) openGallery()
        else Toast.makeText(context, R.string.permission_required, Toast.LENGTH_LONG).show()
    }

    PlaylistCover(
        uri = uri,
        editable = true,
        modifier = Modifier.size(205.dp).clickable(enabled = enabled) {
            val read = Manifest.permission.READ_EXTERNAL_STORAGE
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, read) == PackageManager.PERMISSION_GRANTED
            ) {
                openGallery()
            } else {
                permission.launch(read)
            }
        },
    )
}
