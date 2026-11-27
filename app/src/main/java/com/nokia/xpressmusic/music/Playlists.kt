package com.nokia.xpressmusic.music

data class Playlist(val name: String, val ids: List<Long> = emptyList()) {
    fun toggle(id: Long) = copy(ids = if (id in ids) ids - id else ids + id)
}

/** One playlist per line: the name, a tab and the song ids. */
fun encodePlaylists(lists: List<Playlist>): String =
    lists.joinToString("\n") { "${it.name.replace('\t', ' ').replace('\n', ' ')}\t${it.ids.joinToString(",")}" }

fun decodePlaylists(text: String): List<Playlist> = text.lines().mapNotNull { line ->
    val parts = line.split('\t')
    if (parts.size != 2 || parts[0].isBlank()) null
    else Playlist(parts[0], parts[1].split(',').mapNotNull { it.toLongOrNull() })
}

/** "List 1", "List 2"… skipping the names in use. */
fun nextPlaylistName(base: String, lists: List<Playlist>): String =
    generateSequence(1) { it + 1 }.map { "$base $it" }.first { name -> lists.none { it.name == name } }
