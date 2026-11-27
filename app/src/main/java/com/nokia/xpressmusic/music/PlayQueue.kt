package com.nokia.xpressmusic.music

/** As on the phones: after this long, "back" restarts the song; before it, goes to the previous one. */
const val RESTART_AFTER_MS = 2_000L

enum class Repeat { Off, All, One }

/** What is playing and what comes next. `order` holds indexes into the list that was chosen. */
data class PlayQueue(
    val ids: List<Long> = emptyList(),
    val order: List<Int> = ids.indices.toList(),
    val position: Int = 0,
) {
    val current: Long? get() = order.getOrNull(position)?.let { ids.getOrNull(it) }

    /** `ended` is true when the song finished by itself. Null means playback stops. */
    fun next(repeat: Repeat, ended: Boolean): PlayQueue? = when {
        ids.isEmpty() -> null
        ended && repeat == Repeat.One -> this
        position < order.lastIndex -> copy(position = position + 1)
        // Pressing the key always wraps around; a finished list only does so on "repeat all".
        !ended || repeat == Repeat.All -> copy(position = 0)
        else -> null
    }

    /** Null means: restart the current song. */
    fun previous(elapsedMs: Long): PlayQueue? = when {
        ids.isEmpty() || elapsedMs > RESTART_AFTER_MS -> null
        else -> copy(position = if (position > 0) position - 1 else order.lastIndex)
    }

    /** Shuffling keeps the current song playing and mixes the others after it. */
    fun shuffled(on: Boolean, random: kotlin.random.Random = kotlin.random.Random): PlayQueue {
        val now = order.getOrNull(position) ?: return this
        return if (on) {
            copy(order = listOf(now) + (ids.indices - now).shuffled(random), position = 0)
        } else {
            copy(order = ids.indices.toList(), position = now)
        }
    }

    companion object {
        fun of(ids: List<Long>, start: Int, shuffle: Boolean, random: kotlin.random.Random = kotlin.random.Random) =
            PlayQueue(ids, position = start.coerceIn(0, maxOf(0, ids.lastIndex))).shuffled(shuffle, random)
    }
}

enum class MusicKey { Previous, PlayPause, Next }

/** Who the music keys control. */
enum class MusicTarget { Own, OtherApp, OpenPlayer }

/**
 * Our player while it sounds; otherwise another app that is playing; otherwise whatever we have
 * paused; with nothing at all, the player opens.
 */
fun musicTarget(ownPlaying: Boolean, ownLoaded: Boolean, otherPlaying: Boolean): MusicTarget = when {
    ownPlaying -> MusicTarget.Own
    otherPlaying -> MusicTarget.OtherApp
    ownLoaded -> MusicTarget.Own
    else -> MusicTarget.OpenPlayer
}

fun clock(ms: Long): String {
    val seconds = (ms / 1000).coerceAtLeast(0)
    return "%d:%02d".format(seconds / 60, seconds % 60)
}
