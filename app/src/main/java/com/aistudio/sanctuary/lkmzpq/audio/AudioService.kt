package com.aistudio.sanctuary.lkmzpq.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat

/**
 * Foreground service for ambient audio playback.
 * Required for background audio on Android O+.
 */
class AudioService : Service() {

    companion object {
        const val ACTION_STOP_ALL = "com.aistudio.sanctuary.lkmzpq.ACTION_STOP_ALL"
        private const val CHANNEL_ID = "sanctuary_audio_channel"
        private const val NOTIFICATION_ID = 2001
    }

    private var ambientAudioManager: AmbientAudioManager? = null

    override fun onCreate() {
        super.onCreate()
        ambientAudioManager = AmbientAudioManager(this)
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP_ALL -> {
                ambientAudioManager?.stopCurrent()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        ambientAudioManager?.release()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Sanctuary")
            .setContentText("Playing ambient sounds \uD83C\uDFB5")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Sanctuary Audio",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Ambient soundscapes for meditation"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }
}
