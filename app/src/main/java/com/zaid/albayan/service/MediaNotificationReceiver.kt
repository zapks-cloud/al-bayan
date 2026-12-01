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

    fun showOrUpdateNotification(context: Context, state: AudioEngineState) {
        val track = state.currentTrack ?: return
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

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_silent_mode_off)
            .setLargeIcon(largeIcon)
            .setContentTitle(track.surahName)
            .setContentText("القارئ: ${track.reciterName}")
            .setSubText("البَيان • تلاوة القرآن")
            .setContentIntent(contentPendingIntent)
            .setDeleteIntent(stopPending)
            .setOngoing(state.isPlaying)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(android.R.drawable.ic_media_previous, "السابق", prevPending)
            .addAction(playPauseIcon, playPauseLabel, playPausePending)
            .addAction(android.R.drawable.ic_media_next, "التالي", nextPending)
            .build()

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
