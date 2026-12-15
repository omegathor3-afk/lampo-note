/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

object MusicNotificationManager {

    private const val CHANNEL_ID = "lampo_music_channel"
    private const val CHANNEL_NAME = "LAMPO Ambient Playback"
    private const val NOTIFICATION_ID = 2001

    const val ACTION_PLAY_PAUSE = "com.example.ACTION_PLAY_PAUSE"
    const val ACTION_NEXT = "com.example.ACTION_NEXT"
    const val ACTION_PREVIOUS = "com.example.ACTION_PREVIOUS"
    const val ACTION_STOP = "com.example.ACTION_STOP"

    private var monitorJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Main)

    fun init(context: Context, audioEngine: CosmicAudioEngine) {
        createNotificationChannel(context)
        monitorJob?.cancel()
        monitorJob = scope.launch {
            audioEngine.isPlaying.collectLatest { isPlaying ->
                if (isPlaying) {
                    CosmicPlaybackService.startService(context)
                }
                updateNotification(context, audioEngine)
            }
        }
    }

    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                com.example.ui.AppStrings.musicChannelName(),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = com.example.ui.AppStrings.musicChannelDesc()
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun updateNotification(context: Context, audioEngine: CosmicAudioEngine) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val isPlaying = audioEngine.isPlaying.value
        val currentTrack = audioEngine.currentTrack.value

        if (!isPlaying) {
            // Dismiss notification when playback is stopped
            manager.cancel(NOTIFICATION_ID)
            CosmicPlaybackService.stopService(context)
            return
        }

        // Open app intent
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Play/Pause Action
        val playPauseIntent = Intent(context, MusicNotificationReceiver::class.java).apply {
            action = ACTION_PLAY_PAUSE
        }
        val playPausePending = PendingIntent.getBroadcast(
            context,
            1,
            playPauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Next Action
        val nextIntent = Intent(context, MusicNotificationReceiver::class.java).apply {
            action = ACTION_NEXT
        }
        val nextPending = PendingIntent.getBroadcast(
            context,
            2,
            nextIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Previous Action
        val prevIntent = Intent(context, MusicNotificationReceiver::class.java).apply {
            action = ACTION_PREVIOUS
        }
        val prevPending = PendingIntent.getBroadcast(
            context,
            3,
            prevIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Stop Action
        val stopIntent = Intent(context, MusicNotificationReceiver::class.java).apply {
            action = ACTION_STOP
        }
        val stopPending = PendingIntent.getBroadcast(
            context,
            4,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(currentTrack.title)
            .setContentText(com.example.ui.AppStrings.nowPlayingTitle(category = currentTrack.category.titleFor(com.example.ui.LocaleManager.currentLanguage.value)))
            .setSubText(com.example.ui.AppStrings.ambientSynthesizer())
            .setContentIntent(openPendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.ic_media_previous, com.example.ui.AppStrings.actionPrevious(), prevPending)
            .addAction(
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isPlaying) com.example.ui.AppStrings.actionPause() else com.example.ui.AppStrings.actionPlay(),
                playPausePending
            )
            .addAction(android.R.drawable.ic_media_next, com.example.ui.AppStrings.actionNext(), nextPending)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, com.example.ui.AppStrings.actionStop(), stopPending)
            .build()

        try {
            manager.notify(NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            // Ignored if permission not granted
        }
    }

    fun dismiss(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        manager?.cancel(NOTIFICATION_ID)
    }
}

class MusicNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        val engine = CosmicAudioEngine.activeInstance ?: return
        when (intent?.action) {
            MusicNotificationManager.ACTION_PLAY_PAUSE -> {
                engine.togglePlayPause()
                context?.let { MusicNotificationManager.updateNotification(it, engine) }
            }
            MusicNotificationManager.ACTION_NEXT -> {
                engine.nextTrack()
                engine.play()
                context?.let { MusicNotificationManager.updateNotification(it, engine) }
            }
            MusicNotificationManager.ACTION_PREVIOUS -> {
                engine.previousTrack()
                engine.play()
                context?.let { MusicNotificationManager.updateNotification(it, engine) }
            }
            MusicNotificationManager.ACTION_STOP -> {
                engine.pause()
                context?.let { MusicNotificationManager.dismiss(it) }
            }
        }
    }
}
