package com.aistudio.sanctuary.lkmzpq.ui

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.aistudio.sanctuary.lkmzpq.database.AppDatabase

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: "Sanctuary Reminder"
        val subtitle = intent.getStringExtra("subtitle") ?: ""
        val id = intent.getIntExtra("id", -1)
        val tag = intent.getStringExtra("tag") ?: "MINDFULNESS"
        
        sendNotification(context, title, subtitle)

        // Re-schedule for the next day
        if (id != -1) {
            val db = AppDatabase.getDatabase(context)
            Thread {
                val reminder = db.reminderDao().getAllRemindersSync().find { it.id == id }
                if (reminder != null && reminder.isEnabled) {
                    val scheduler = ReminderScheduler(context)
                    scheduler.scheduleReminder(reminder.id, reminder.timeStr, reminder.title, reminder.subtitle)
                }
            }.start()
        }
    }

    private fun sendNotification(context: Context, title: String, message: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "sanctuary_reminders"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Sanctuary Mindful Alarms",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Heads up wellness reminders and silent states"
                enableLights(true)
                lightColor = android.graphics.Color.YELLOW
            }
            notificationManager.createNotificationChannel(channel)
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_chat)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)

        val notificationId = (System.currentTimeMillis() % 10000).toInt()
        notificationManager.notify(notificationId, builder.build())
    }
}
