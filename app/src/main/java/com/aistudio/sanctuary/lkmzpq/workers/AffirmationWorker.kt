package com.aistudio.sanctuary.lkmzpq.workers

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.aistudio.sanctuary.lkmzpq.MainActivity
import com.aistudio.sanctuary.lkmzpq.R
import com.aistudio.sanctuary.lkmzpq.database.AppDatabase
import kotlinx.coroutines.flow.first

class AffirmationWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        try {
            val db = AppDatabase.getDatabase(context)
            val allAffirmations = db.affirmationDao().getAllAffirmationsSync()

            // Only pick from user's selected goal categories
            val goalPrefs = db.goalPreferenceDao().getAllGoalPreferencesFlow().first()
            val activeCategories = goalPrefs.filter { it.isSelected }.map { it.category }
            val pool = if (activeCategories.isEmpty()) allAffirmations
                       else allAffirmations.filter { it.category in activeCategories }

            if (pool.isNotEmpty()) {
                val quote = pool.random()
                showNotification(quote.text, quote.category)
            }

            return Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            return Result.failure()
        }
    }

    private fun showNotification(affirmationText: String, category: String = "Affirmation") {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "sanctuary_daily_affirmations"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Daily Affirmations",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Your personalized daily affirmations"
                enableLights(true)
                lightColor = android.graphics.Color.parseColor("#D4AF37")
            }
            notificationManager.createNotificationChannel(channel)
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Category emoji map for richer notifications
        val categoryEmoji = mapOf(
            "Confidence" to "💪", "Gratitude" to "🙏", "Success" to "🚀",
            "Love" to "❤️", "Health" to "🌿", "Abundance" to "✨",
            "Self-Love" to "💛", "Peace" to "🕊️", "Exam Anxiety" to "📚",
            "Grief" to "🌸", "Postpartum" to "👶", "Interview Prep" to "🎯",
            "Public Speaking" to "🎤", "Body Image" to "🦋"
        )
        val emoji = categoryEmoji[category] ?: "✨"
        val notifTitle = "$emoji $category"

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(notifTitle)
            .setContentText(affirmationText)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(affirmationText)
                    .setBigContentTitle(notifTitle)
                    .setSummaryText("Sanctuary • Daily Affirmation")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setColor(android.graphics.Color.parseColor("#D4AF37"))

        notificationManager.notify(1001, builder.build())
    }
}
