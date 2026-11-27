package com.nokia.xpressmusic.service

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.drawable.Icon
import android.os.IBinder
import com.nokia.xpressmusic.MainActivity
import com.nokia.xpressmusic.R
import com.nokia.xpressmusic.music.Player

private const val CHANNEL = "music"
private const val ID = 1
private const val ACTION_TOGGLE = "com.nokia.xpressmusic.TOGGLE"
private const val ACTION_NEXT = "com.nokia.xpressmusic.NEXT"
private const val ACTION_PREVIOUS = "com.nokia.xpressmusic.PREVIOUS"
private const val ACTION_CLOSE = "com.nokia.xpressmusic.CLOSE"

/** Keeps [Player] alive in the background and shows its controls. */
class MusicService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        running = this
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.music_player), NotificationManager.IMPORTANCE_LOW),
        )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // The notification goes first: a service started in the foreground must show it at once.
        if (Player.track == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        startForeground(ID, build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        when (intent?.action) {
            ACTION_TOGGLE -> Player.toggle()
            ACTION_NEXT -> Player.next()
            ACTION_PREVIOUS -> Player.previous()
            ACTION_CLOSE -> Player.stop()
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        running = null
        super.onDestroy()
    }

    // Swiping the app away from recents closes the music too.
    override fun onTaskRemoved(rootIntent: Intent?) = Player.stop()

    private fun action(name: String, icon: Int, label: Int) = Notification.Action.Builder(
        Icon.createWithResource(this, icon), getString(label),
        PendingIntent.getService(
            this, name.hashCode(), Intent(this, MusicService::class.java).setAction(name), PendingIntent.FLAG_IMMUTABLE,
        ),
    ).build()

    private fun build(): Notification {
        val track = Player.track
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE,
        )
        return Notification.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_note)
            .setContentTitle(track?.title.orEmpty())
            .setContentText(track?.artist.orEmpty())
            .setContentIntent(open)
            .setOngoing(Player.playing)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(action(ACTION_PREVIOUS, android.R.drawable.ic_media_previous, R.string.music_previous))
            .addAction(
                if (Player.playing) action(ACTION_TOGGLE, android.R.drawable.ic_media_pause, R.string.music_pause)
                else action(ACTION_TOGGLE, android.R.drawable.ic_media_play, R.string.music_play),
            )
            .addAction(action(ACTION_NEXT, android.R.drawable.ic_media_next, R.string.music_next))
            .addAction(action(ACTION_CLOSE, android.R.drawable.ic_menu_close_clear_cancel, R.string.music_close))
            .setStyle(
                Notification.MediaStyle().setMediaSession(Player.session?.sessionToken)
                    .setShowActionsInCompactView(0, 1, 2),
            )
            .build()
    }

    companion object {
        private var running: MusicService? = null

        // Media notifications tied to a MediaSession need no notification permission.
        @SuppressLint("NotificationPermission")
        fun refresh() {
            val service = running ?: return
            service.getSystemService(NotificationManager::class.java).notify(ID, service.build())
        }
    }
}
