package com.nokia.xpressmusic.music

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.MediaPlayer
import android.media.audiofx.Equalizer
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.PowerManager
import android.os.SystemClock
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.nokia.xpressmusic.service.MusicService

/**
 * The phone's own music player. It lives with the process, so music keeps playing with the screen
 * off; [MusicService] keeps the process alive while it sounds. State is observable by Compose.
 * Nothing here ticks: the position is read by the screens only while they are visible.
 */
object Player {
    var track by mutableStateOf<Track?>(null)
        private set
    var playing by mutableStateOf(false)
        private set
    var muted by mutableStateOf(false)
        private set
    var queue by mutableStateOf(PlayQueue())
        private set
    var shuffle by mutableStateOf(false)
        private set
    var repeat by mutableStateOf(Repeat.Off)
    /** Index of the equalizer preset, or -1 for flat sound. */
    var preset by mutableIntStateOf(-1)
        private set

    private lateinit var app: Context
    private var library: Map<Long, Track> = emptyMap()
    private var media: MediaPlayer? = null
    private var equalizer: Equalizer? = null
    private var prepared = false
    /** Songs that failed one after another, so a broken library cannot loop forever. */
    private var failures = 0
    var session: MediaSession? = null
        private set

    private val audio get() = app.getSystemService(AudioManager::class.java)
    private val attributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()
    private var resumeOnFocus = false
    private val focus by lazy {
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN).setAudioAttributes(attributes)
            .setOnAudioFocusChangeListener { change ->
                when (change) {
                    AudioManager.AUDIOFOCUS_GAIN -> if (resumeOnFocus) play()
                    // A call or an alarm: pause, and come back when it ends.
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK,
                    -> if (playing) { pause(); resumeOnFocus = true }
                    AudioManager.AUDIOFOCUS_LOSS -> pause()
                }
            }.build()
    }
    // Unplugged headphones must not send the music to the loudspeaker.
    private val noisy = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = pause()
    }
    private var noisyRegistered = false

    fun setUp(context: Context, savedShuffle: Boolean, savedRepeat: Repeat, savedPreset: Int) {
        if (::app.isInitialized) return
        app = context.applicationContext
        shuffle = savedShuffle
        repeat = savedRepeat
        preset = savedPreset
    }

    fun start(tracks: List<Track>, index: Int) {
        if (tracks.isEmpty()) return
        library = tracks.associateBy { it.id }
        queue = PlayQueue.of(tracks.map { it.id }, index, shuffle)
        failures = 0
        load(andPlay = true)
    }

    fun toggle() = if (playing) pause() else play()

    fun play() {
        if (track == null) return
        if (media == null) return load(andPlay = true)
        resumeOnFocus = false
        if (!prepared) return
        if (audio.requestAudioFocus(focus) != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return
        if (runCatching { media?.start() }.isFailure) return
        playing = true
        if (!noisyRegistered) {
            ContextCompat.registerReceiver(
                app, noisy, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY), ContextCompat.RECEIVER_NOT_EXPORTED,
            )
            noisyRegistered = true
        }
        publish()
        // May be refused when started from the background; the music still plays.
        runCatching { ContextCompat.startForegroundService(app, Intent(app, MusicService::class.java)) }
    }

    fun pause() {
        resumeOnFocus = false
        if (!playing) return
        runCatching { media?.pause() }
        playing = false
        unregisterNoisy()
        publish()
    }

    /** Closes the player: nothing keeps running. */
    fun stop() {
        pause()
        release()
        session?.release()
        session = null
        track = null
        queue = PlayQueue()
        if (::app.isInitialized) {
            audio.abandonAudioFocusRequest(focus)
            app.stopService(Intent(app, MusicService::class.java))
        }
    }

    fun next() = move(queue.next(repeat, ended = false), playing)

    fun previous() {
        val target = queue.previous(positionMs())
        if (target == null) seekTo(0) else move(target, playing)
    }

    private fun move(target: PlayQueue?, andPlay: Boolean) {
        if (target == null) return
        queue = target
        load(andPlay)
    }

    fun positionMs(): Long = if (prepared) runCatching { media?.currentPosition?.toLong() }.getOrNull() ?: 0L else 0L

    fun seekTo(ms: Long) {
        if (!prepared) return
        runCatching { media?.seekTo(ms.coerceIn(0, track?.durationMs ?: 0).toInt()) }
        publish()
    }

    fun toggleMute() {
        muted = !muted
        applyVolume()
    }

    fun chooseShuffle(on: Boolean) {
        shuffle = on
        queue = queue.shuffled(on)
    }

    private fun applyVolume() {
        val level = if (muted) 0f else 1f
        runCatching { media?.setVolume(level, level) }
    }

    private fun load(andPlay: Boolean) {
        val wanted = queue.current?.let { library[it] } ?: return
        release()
        track = wanted
        val player = MediaPlayer()
        media = player
        player.setAudioAttributes(attributes)
        player.setWakeMode(app, PowerManager.PARTIAL_WAKE_LOCK)
        player.setOnPreparedListener {
            if (media !== it) return@setOnPreparedListener
            prepared = true
            failures = 0
            applyVolume()
            attachEqualizer(it.audioSessionId)
            if (andPlay) play() else publish()
        }
        player.setOnCompletionListener {
            if (media !== it) return@setOnCompletionListener
            val after = queue.next(repeat, ended = true)
            if (after == null) pause() else move(after, andPlay = true)
        }
        // A broken file is skipped.
        player.setOnErrorListener { broken, _, _ ->
            if (media === broken) skipBroken()
            true
        }
        runCatching {
            player.setDataSource(app, wanted.uri)
            player.prepareAsync()
        }.onFailure { skipBroken() }
        publish()
    }

    private fun skipBroken() {
        val after = queue.next(Repeat.All, ended = false)
        if (++failures >= minOf(queue.ids.size, 5) || after == null) {
            pause()
            release()
        } else {
            move(after, andPlay = true)
        }
    }

    private fun release() {
        prepared = false
        runCatching { equalizer?.release() }
        equalizer = null
        runCatching { media?.release() }
        media = null
        playing = false
        unregisterNoisy()
    }

    private fun unregisterNoisy() {
        if (noisyRegistered) {
            app.unregisterReceiver(noisy)
            noisyRegistered = false
        }
    }

    private fun attachEqualizer(audioSession: Int) {
        // Not every phone offers an equalizer.
        equalizer = runCatching { Equalizer(0, audioSession) }.getOrNull()
        choosePreset(preset)
    }

    /** The preset names the phone offers; empty while nothing has been played. */
    fun presetNames(): List<String> = equalizer?.let { eq ->
        // Android can return the names padded with null characters.
        runCatching { (0 until eq.numberOfPresets).map { eq.getPresetName(it.toShort()).substringBefore('\u0000') } }
            .getOrNull()
    }.orEmpty()

    fun choosePreset(index: Int) {
        preset = index
        val eq = equalizer ?: return
        runCatching {
            if (index in 0 until eq.numberOfPresets) {
                eq.usePreset(index.toShort())
                eq.enabled = true
            } else {
                eq.enabled = false
            }
        }
    }

    /** Tells Android what is playing, for the notification, headset buttons and the system player. */
    private fun publish() {
        val current = track ?: return
        val active = session ?: MediaSession(app, "XpressMusic").also { created ->
            created.setCallback(object : MediaSession.Callback() {
                override fun onPlay() = play()
                override fun onPause() = pause()
                override fun onSkipToNext() = next()
                override fun onSkipToPrevious() = previous()
                override fun onSeekTo(pos: Long) = seekTo(pos)
                override fun onStop() = stop()
            })
            created.isActive = true
            session = created
        }
        active.setMetadata(
            MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, current.title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, current.artist)
                .putString(MediaMetadata.METADATA_KEY_ALBUM, current.album)
                .putLong(MediaMetadata.METADATA_KEY_DURATION, current.durationMs)
                .build(),
        )
        active.setPlaybackState(
            PlaybackState.Builder()
                .setActions(
                    PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or
                        PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS or
                        PlaybackState.ACTION_SEEK_TO or PlaybackState.ACTION_STOP,
                )
                .setState(
                    if (playing) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,
                    positionMs(), if (playing) 1f else 0f, SystemClock.elapsedRealtime(),
                )
                .build(),
        )
        MusicService.refresh()
    }
}
