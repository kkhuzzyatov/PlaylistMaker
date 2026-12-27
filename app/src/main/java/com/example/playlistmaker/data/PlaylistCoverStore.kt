package com.example.playlistmaker.data

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.IOException

class PlaylistCoverStore(context: Context) {
    private val directory = File(context.filesDir, "playlist-covers")
    private val resolver = context.contentResolver

    // ACTION_PICK can grant read access only for the lifetime of the activity.
    fun copyFrom(source: String): String {
        val uri = Uri.parse(source)
        if (uri.scheme != "content") throw IOException("Expected a content URI")
        directory.mkdirs()
        val file = File.createTempFile("cover-", ".img", directory)
        try {
            val stream = resolver.openInputStream(uri) ?: throw IOException("Cannot open cover")
            stream.use { input -> file.outputStream().use { output -> input.copyTo(output) } }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.path, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) throw IOException("Invalid cover")
            return Uri.fromFile(file).toString()
        } catch (error: Exception) {
            file.delete()
            throw error
        }
    }

    fun delete(uri: String) {
        val parsed = Uri.parse(uri)
        if (parsed.scheme != "file") return
        val file = File(parsed.path ?: return)
        if (file.parentFile == directory) file.delete()
    }
}
