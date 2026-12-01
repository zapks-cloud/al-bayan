package com.zaid.albayan.service

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import android.app.Service
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Bundle
import android.os.IBinder
import com.zaid.albayan.notify.ReminderPrefs
import com.zaid.albayan.MainActivity
import com.zaid.albayan.R

class MediaNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        when (intent?.action) {
            ACTION_TOGGLE_PLAY -> AudioPlaybackController.togglePlayPause()
            ACTION_NEXT -> AudioPlaybackController.nextTrack()
            ACTION_PREV -> AudioPlaybackController.prevTrack()
            ACTION_STOP -> {
                AudioPlaybackController.setPlaying(false)
                MediaNotificationHelper.cancelNotification(context)
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE_PLAY = "com.zaid.albayan.ACTION_TOGGLE_PLAY"
        const val ACTION_NEXT = "com.zaid.albayan.ACTION_NEXT"
        const val ACTION_PREV = "com.zaid.albayan.ACTION_PREV"
        const val ACTION_STOP = "com.zaid.albayan.ACTION_STOP"
    }
}

object MediaNotificationHelper {
    private const val CHANNEL_ID = "al_bayan_quran_playback_channel"
    private const val NOTIFICATION_ID = 11401

    private fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "تلاوة القرآن الكريم - البيان",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "عناصر التحكم بتشغيل التلاوات على شاشة القفل والإشعارات"
                setShowBadge(false)
            }
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    private var session: MediaSession? = null

    /** Platform MediaSession: gives lock-screen and Bluetooth controls and the media notification template. */
    private fun ensureSession(context: Context): MediaSession {
        session?.let { return it }
        val s = MediaSession(context.applicationContext, "AlBayanPlayback")
        s.setCallback(object : MediaSession.Callback() {
            override fun onPlay() { AudioPlaybackController.setPlaying(true) }
            override fun onPause() { AudioPlaybackController.setPlaying(false) }
            override fun onSkipToNext() { AudioPlaybackController.nextTrack() }
            override fun onSkipToPrevious() { AudioPlaybackController.prevTrack() }
            override fun onSeekTo(pos: Long) { AudioPlaybackController.seekTo(pos.toInt()) }
        })
        s.isActive = true
        session = s
        return s
    }

    private fun updateSession(context: Context, state: AudioEngineState): MediaSession {
        val s = ensureSession(context)
        val actions = PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS or PlaybackState.ACTION_SEEK_TO
        s.setPlaybackState(
            PlaybackState.Builder()
                .setActions(actions)
                .setState(
                    if (state.isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,
                    state.progressMs.toLong(), if (state.isPlaying) state.playbackRate else 0f
                )
                .build()
        )
        state.currentTrack?.let { t ->
            s.setMetadata(
                android.media.MediaMetadata.Builder()
                    .putString(android.media.MediaMetadata.METADATA_KEY_TITLE, t.surahName)
                    .putString(android.media.MediaMetadata.METADATA_KEY_ARTIST, t.reciterName)
                    .putLong(android.media.MediaMetadata.METADATA_KEY_DURATION, state.durationMs.toLong())
                    .build()
            )
        }
        return s
    }

    /** The notification for the current state, or null when there is no track or the user turned playback notifications off. */
    fun build(context: Context, state: AudioEngineState): android.app.Notification? {
        val track = state.currentTrack ?: return null
        val prefs = ReminderPrefs.load(context)
        if (!prefs.master || !prefs.playback) return null
        ensureChannel(context)
        val session = updateSession(context, state)
        val b = builder(context, state, track)
        b.addExtras(Bundle().apply {
            putString("android.template", "android.app.Notification\$MediaStyle")
            putParcelable("android.mediaSession", session.sessionToken)
            putIntArray("android.compactActions", intArrayOf(0, 1, 2))
        })
        return b.build()
    }

    fun showOrUpdateNotification(context: Context, state: AudioEngineState) {
        val track = state.currentTrack ?: return
        val prefs = ReminderPrefs.load(context)
        if (!prefs.master || !prefs.playback) {
            cancelNotification(context)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        ensureChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            100,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevPending = createActionPendingIntent(context, MediaNotificationReceiver.ACTION_PREV, 101)
        val playPausePending = createActionPendingIntent(context, MediaNotificationReceiver.ACTION_TOGGLE_PLAY, 102)
        val nextPending = createActionPendingIntent(context, MediaNotificationReceiver.ACTION_NEXT, 103)
        val stopPending = createActionPendingIntent(context, MediaNotificationReceiver.ACTION_STOP, 104)

        val largeIcon = BitmapFactory.decodeResource(
            context.resources,
            R.drawable.img_hero_mosque_1794166752669
        )

        val playPauseLabel = if (state.isPlaying) "إيقاف مؤقت" else "تشغيل"
        val playPauseIcon = if (state.isPlaying) {
            android.R.drawable.ic_media_pause
        } else {
            android.R.drawable.ic_media_play
        }

        val notification = build(context, state) ?: return
        if (state.isPlaying && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // A foreground service keeps playback alive when the app is in the background.
            try { context.startForegroundService(Intent(context, PlaybackService::class.java)) } catch (_: Exception) {}
        } else if (!state.isPlaying) {
            context.stopService(Intent(context, PlaybackService::class.java))
        }
        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
        }
    }

    fun cancelNotification(context: Context) {
        try {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        } catch (_: Exception) {
        }
    }

    private fun builder(context: Context, state: AudioEngineState, track: com.zaid.albayan.data.AudioTrack): NotificationCompat.Builder {
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context, 100, openAppIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val prevPending = createActionPendingIntent(context, MediaNotificationReceiver.ACTION_PREV, 101)
        val playPausePending = createActionPendingIntent(context, MediaNotificationReceiver.ACTION_TOGGLE_PLAY, 102)
        val nextPending = createActionPendingIntent(context, MediaNotificationReceiver.ACTION_NEXT, 103)
        val stopPending = createActionPendingIntent(context, MediaNotificationReceiver.ACTION_STOP, 104)
        val largeIcon = BitmapFactory.decodeResource(context.resources, R.drawable.img_hero_mosque_1794166752669)
        val playPauseLabel = if (state.isPlaying) "إيقاف مؤقت" else "تشغيل"
        val playPauseIcon = if (state.isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setLargeIcon(largeIcon)
            .setContentTitle(track.surahName)
            .setContentText("القارئ: ${track.reciterName}")
            .setSubText("البَيان • تلاوة القرآن")
            .setContentIntent(contentPendingIntent)
            .setDeleteIntent(stopPending)
            .setOngoing(state.isPlaying)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(android.R.drawable.ic_media_previous, "السابق", prevPending)
            .addAction(playPauseIcon, playPauseLabel, playPausePending)
            .addAction(android.R.drawable.ic_media_next, "التالي", nextPending)
    }

    private fun createActionPendingIntent(context: Context, action: String, reqCode: Int): PendingIntent {
        val intent = Intent(context, MediaNotificationReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}


/** Foreground service so Quran audio keeps playing, with its notification, when the app is closed. */
class PlaybackService : Service() {
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val n = MediaNotificationHelper.build(this, AudioPlaybackController.state.value)
        if (n == null) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(11401, n, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(11401, n)
        }
        return START_NOT_STICKY
    }
}
