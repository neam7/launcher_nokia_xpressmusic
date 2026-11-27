package com.nokia.xpressmusic.music

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore

data class Track(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
) {
    val uri: Uri get() = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
}

/** The music saved on the phone: not ringtones, alarms or voice notes. */
fun loadTracks(context: Context): List<Track> {
    val columns = arrayOf(
        MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST,
        MediaStore.Audio.Media.ALBUM, MediaStore.Audio.Media.DURATION,
    )
    val tracks = mutableListOf<Track>()
    try {
        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, columns,
            "${MediaStore.Audio.Media.IS_MUSIC} != 0", null, "${MediaStore.Audio.Media.TITLE} COLLATE NOCASE",
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                // MediaStore writes "<unknown>" for missing tags.
                fun text(column: Int) = cursor.getString(column).orEmpty().takeUnless { it == "<unknown>" }.orEmpty()
                tracks += Track(
                    cursor.getLong(0), text(1), text(2), text(3), cursor.getLong(4),
                )
            }
        }
    } catch (e: SecurityException) {
        // The permission was withdrawn: an empty library.
    }
    return tracks
}
