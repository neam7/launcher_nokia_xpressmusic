package com.nokia.xpressmusic.music

import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.view.KeyEvent
import com.nokia.xpressmusic.service.XpressNotificationListenerService

/** What another app is playing. */
data class ExternalSong(val app: String, val title: String, val artist: String, val playing: Boolean)

/**
 * The music keys. Sending media keys to other apps needs no permission; reading what they play
 * needs the same notification access as the notices on the home screen.
 */
class MusicRemote(private val context: Context) {
    private val audio = context.getSystemService(AudioManager::class.java)
    /** The last key went to another app, which may now be paused and waiting for "play". */
    private var lastOther = false

    /** Our own player was started from the screen, so the keys are ours again. */
    fun ownStarted() {
        lastOther = false
    }

    /** Returns where the key went; [MusicTarget.OpenPlayer] is left to the caller. */
    fun press(key: MusicKey): MusicTarget {
        // `isMusicActive` also hears our own player, so it only counts while ours is silent.
        val other = !Player.playing && (lastOther || audio.isMusicActive)
        val target = musicTarget(Player.playing, Player.track != null, other)
        when (target) {
            MusicTarget.Own -> {
                lastOther = false
                when (key) {
                    MusicKey.Previous -> Player.previous()
                    MusicKey.PlayPause -> Player.toggle()
                    MusicKey.Next -> Player.next()
                }
            }
            MusicTarget.OtherApp -> {
                lastOther = true
                send(
                    when (key) {
                        MusicKey.Previous -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
                        MusicKey.PlayPause -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
                        MusicKey.Next -> KeyEvent.KEYCODE_MEDIA_NEXT
                    },
                )
            }
            MusicTarget.OpenPlayer -> {}
        }
        return target
    }

    private fun send(code: Int) {
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, code))
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, code))
    }

    /** Null without notification access or when no other app has a player open. */
    fun external(): ExternalSong? {
        val sessions = runCatching {
            context.getSystemService(MediaSessionManager::class.java)
                .getActiveSessions(ComponentName(context, XpressNotificationListenerService::class.java))
        }.getOrNull().orEmpty().filter { it.packageName != context.packageName }
        val session = sessions.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?: sessions.firstOrNull() ?: return null
        val metadata = session.metadata ?: return null
        val title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE) ?: return null
        val packages = context.packageManager
        val app = runCatching {
            packages.getApplicationLabel(packages.getApplicationInfo(session.packageName, 0)).toString()
        }.getOrDefault(session.packageName)
        return ExternalSong(
            app, title, metadata.getString(MediaMetadata.METADATA_KEY_ARTIST).orEmpty(),
            session.playbackState?.state == PlaybackState.STATE_PLAYING,
        )
    }
}
