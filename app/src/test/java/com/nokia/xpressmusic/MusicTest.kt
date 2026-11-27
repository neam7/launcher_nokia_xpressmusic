package com.nokia.xpressmusic

import com.nokia.xpressmusic.music.MusicTarget
import com.nokia.xpressmusic.music.PlayQueue
import com.nokia.xpressmusic.music.Repeat
import com.nokia.xpressmusic.music.clock
import com.nokia.xpressmusic.music.musicTarget
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MusicTest {
    private val queue = PlayQueue.of(listOf(10, 20, 30), start = 0, shuffle = false)

    @Test
    fun aFinishedListStopsUnlessItRepeats() {
        val last = queue.copy(position = 2)
        assertNull(last.next(Repeat.Off, ended = true))
        assertEquals(10L, last.next(Repeat.All, ended = true)?.current)
        assertEquals(30L, last.next(Repeat.One, ended = true)?.current)
        // The key itself always moves on, even on "repeat one".
        assertEquals(10L, last.next(Repeat.One, ended = false)?.current)
    }

    @Test
    fun backRestartsALateSongAndOtherwiseGoesBack() {
        assertNull(queue.copy(position = 1).previous(5_000))
        assertEquals(10L, queue.copy(position = 1).previous(500)?.current)
        assertEquals(30L, queue.previous(500)?.current)
    }

    @Test
    fun shufflingKeepsTheSongAndPlaysEveryOtherOnce() {
        val mixed = PlayQueue.of((1L..20L).toList(), start = 4, shuffle = true, random = Random(1))
        assertEquals(5L, mixed.current)
        assertEquals((0..19).toList(), mixed.order.sorted())
        val plain = mixed.copy(position = 3).let { it to it.shuffled(false) }
        assertEquals(plain.first.current, plain.second.current)
    }

    @Test
    fun anEmptyQueueDoesNothing() {
        val empty = PlayQueue()
        assertNull(empty.current)
        assertNull(empty.next(Repeat.All, ended = false))
        assertNull(empty.previous(0))
        assertEquals(empty, empty.shuffled(true))
    }

    @Test
    fun theMusicKeysFollowWhoeverIsPlaying() {
        assertEquals(MusicTarget.Own, musicTarget(ownPlaying = true, ownLoaded = true, otherPlaying = true))
        assertEquals(MusicTarget.OtherApp, musicTarget(ownPlaying = false, ownLoaded = true, otherPlaying = true))
        assertEquals(MusicTarget.Own, musicTarget(ownPlaying = false, ownLoaded = true, otherPlaying = false))
        assertEquals(MusicTarget.OpenPlayer, musicTarget(ownPlaying = false, ownLoaded = false, otherPlaying = false))
        assertEquals("3:05", clock(185_900))
    }
}
