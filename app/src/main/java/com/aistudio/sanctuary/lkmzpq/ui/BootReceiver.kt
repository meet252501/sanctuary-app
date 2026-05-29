package com.aistudio.sanctuary.lkmzpq.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.aistudio.sanctuary.lkmzpq.database.AppDatabase

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Device rebooted. Rescheduling Sanctuary reminders...")
            val db = AppDatabase.getDatabase(context)
            Thread {
                val reminders = db.reminderDao().getAllRemindersSync()
                val scheduler = ReminderScheduler(context)
                for (reminder in reminders) {
                    if (reminder.isEnabled) {
                        scheduler.scheduleReminder(reminder.id, reminder.timeStr, reminder.title, reminder.subtitle)
                    }
                }
            }.start()
        }
    }
}
