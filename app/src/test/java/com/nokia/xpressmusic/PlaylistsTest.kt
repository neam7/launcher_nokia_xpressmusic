package com.nokia.xpressmusic

import com.nokia.xpressmusic.music.Playlist
import com.nokia.xpressmusic.music.decodePlaylists
import com.nokia.xpressmusic.music.encodePlaylists
import com.nokia.xpressmusic.music.nextPlaylistName
import org.junit.Assert.assertEquals
import org.junit.Test

class PlaylistsTest {
    @Test
    fun savedListsComeBackAsTheyWere() {
        val lists = listOf(Playlist("List 1", listOf(3, 1)), Playlist("Empty"))
        assertEquals(lists, decodePlaylists(encodePlaylists(lists)))
        assertEquals(emptyList<Playlist>(), decodePlaylists(""))
        assertEquals("List 2", nextPlaylistName("List", lists))
        assertEquals(listOf(1L), Playlist("a", listOf(3, 1)).toggle(3).ids)
    }
}
