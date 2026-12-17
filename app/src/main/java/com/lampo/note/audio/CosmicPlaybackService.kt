/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

package com.lampo.note.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.lampo.note.MainActivity
import com.lampo.note.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class CosmicPlaybackService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Main)
    private var playbackJob: Job? = null

    companion object {
        const val CHANNEL_ID = "lampo_music_playback_channel"
        const val CHANNEL_NAME = "LAMPO Ambient Music Playback" // system settings label, brand name kept
        const val NOTIFICATION_ID = 2001

        const val ACTION_START_PLAYBACK = "com.lampo.note.audio.ACTION_START_PLAYBACK"
        const val ACTION_STOP_PLAYBACK = "com.lampo.note.audio.ACTION_STOP_PLAYBACK"

        fun startService(context: Context) {
            val intent = Intent(context, CosmicPlaybackService::class.java).apply {
                action = ACTION_START_PLAYBACK
            }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (e: Exception) {
                // Handle background start restriction if applicable
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, CosmicPlaybackService::class.java).apply {
                action = ACTION_STOP_PLAYBACK
            }
            try {
                context.startService(intent)
            } catch (e: Exception) {
                // Ignored
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_PLAYBACK -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START_PLAYBACK -> {
                val engine = CosmicAudioEngine.activeInstance
                val notification = buildPlaybackNotification(engine)
                startForeground(NOTIFICATION_ID, notification)
                observeAudioEngine()
            }
            else -> {
                val engine = CosmicAudioEngine.activeInstance
                val notification = buildPlaybackNotification(engine)
                startForeground(NOTIFICATION_ID, notification)
                observeAudioEngine()
            }
        }
        return START_STICKY
    }

    private fun observeAudioEngine() {
        playbackJob?.cancel()
        playbackJob = serviceScope.launch {
            val engine = CosmicAudioEngine.activeInstance ?: return@launch
            engine.isPlaying.collectLatest { isPlaying ->
                if (!isPlaying) {
                    // Update notification or stop
                    val notification = buildPlaybackNotification(engine)
                    val manager = getSystemService(NotificationManager::class.java)
                    manager?.notify(NOTIFICATION_ID, notification)
                } else {
                    val notification = buildPlaybackNotification(engine)
                    startForeground(NOTIFICATION_ID, notification)
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                com.lampo.note.ui.AppStrings.playbackChannelName(),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = com.lampo.note.ui.AppStrings.playbackChannelDesc()
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun buildPlaybackNotification(engine: CosmicAudioEngine?): Notification {
        val isPlaying = engine?.isPlaying?.value ?: false
        val currentTrack = engine?.currentTrack?.value ?: AmbientTrack.INTERSTELLAR_DRIFT

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val prevIntent = Intent(this, MusicNotificationReceiver::class.java).apply {
            action = MusicNotificationManager.ACTION_PREVIOUS
        }
        val prevPending = PendingIntent.getBroadcast(
            this,
            1,
            prevIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playPauseIntent = Intent(this, MusicNotificationReceiver::class.java).apply {
            action = MusicNotificationManager.ACTION_PLAY_PAUSE
        }
        val playPausePending = PendingIntent.getBroadcast(
            this,
            2,
            playPauseIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val nextIntent = Intent(this, MusicNotificationReceiver::class.java).apply {
            action = MusicNotificationManager.ACTION_NEXT
        }
        val nextPending = PendingIntent.getBroadcast(
            this,
            3,
            nextIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, MusicNotificationReceiver::class.java).apply {
            action = MusicNotificationManager.ACTION_STOP
        }
        val stopPending = PendingIntent.getBroadcast(
            this,
            4,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(currentTrack.titleFor(com.lampo.note.ui.LocaleManager.currentLanguage.value))
            .setContentText(com.lampo.note.ui.AppStrings.nowPlayingTitle(category = currentTrack.category.titleFor(com.lampo.note.ui.LocaleManager.currentLanguage.value)))
            .setSubText(if (isPlaying) com.lampo.note.ui.AppStrings.statusPlaying() else com.lampo.note.ui.AppStrings.statusPaused())
            .setContentIntent(openPendingIntent)
            .setOngoing(isPlaying)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(android.R.drawable.ic_media_previous, com.lampo.note.ui.AppStrings.actionPrevious(), prevPending)
            .addAction(
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isPlaying) com.lampo.note.ui.AppStrings.actionPause() else com.lampo.note.ui.AppStrings.actionPlay(),
                playPausePending
            )
            .addAction(android.R.drawable.ic_media_next, com.lampo.note.ui.AppStrings.actionNext(), nextPending)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, com.lampo.note.ui.AppStrings.actionStop(), stopPending)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        playbackJob?.cancel()
    }
}
