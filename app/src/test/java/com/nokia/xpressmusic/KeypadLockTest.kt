package com.nokia.xpressmusic

import com.nokia.xpressmusic.ui.lock.UNLOCK_WINDOW_MS
import com.nokia.xpressmusic.ui.lock.unlocks
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class KeypadLockTest {
    @Test
    fun onlyStarRightAfterMenuUnlocks() {
        assertTrue(unlocks(1_000, '*', 1_500))
        assertFalse(unlocks(0, '*', 1_500))
        assertFalse(unlocks(1_000, '#', 1_500))
        assertFalse(unlocks(1_000, '*', 1_001 + UNLOCK_WINDOW_MS))
    }
}
