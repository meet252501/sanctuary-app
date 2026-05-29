package com.aistudio.sanctuary.lkmzpq.ui

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.aistudio.sanctuary.lkmzpq.MainActivity
import com.aistudio.sanctuary.lkmzpq.R
import com.aistudio.sanctuary.lkmzpq.database.AppDatabase
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

class AffirmationWidgetProvider : AppWidgetProvider() {

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.aistudio.sanctuary.lkmzpq.ACTION_REFRESH_WIDGET"
        const val ACTION_OPEN_BREATHE = "com.aistudio.sanctuary.lkmzpq.ACTION_OPEN_BREATHE"
    }

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(
                ComponentName(context, AffirmationWidgetProvider::class.java)
            )
            onUpdate(context, appWidgetManager, appWidgetIds)
        } else if (intent.action == ACTION_OPEN_BREATHE) {
            val breatheIntent = Intent(context, MainActivity::class.java).apply {
                putExtra("destination", "breathe")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            context.startActivity(breatheIntent)
        }
    }
}

@OptIn(DelicateCoroutinesApi::class)
internal fun updateAppWidget(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetId: Int
) {
    val views = RemoteViews(context.packageName, R.layout.widget_affirmation)

    // Open App on click
    val openAppIntent = Intent(context, MainActivity::class.java)
    val openAppPending = PendingIntent.getActivity(
        context,
        0,
        openAppIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    views.setOnClickPendingIntent(R.id.widget_quote, openAppPending)

    // Setup refresh intent
    val refreshIntent = Intent(context, AffirmationWidgetProvider::class.java).apply {
        action = AffirmationWidgetProvider.ACTION_REFRESH_WIDGET
    }
    val pendingRefresh = PendingIntent.getBroadcast(
        context,
        1,
        refreshIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    views.setOnClickPendingIntent(R.id.widget_refresh_btn, pendingRefresh)
    views.setOnClickPendingIntent(R.id.widget_root, pendingRefresh)

    // Setup breathe intent
    val breatheIntent = Intent(context, AffirmationWidgetProvider::class.java).apply {
        action = AffirmationWidgetProvider.ACTION_OPEN_BREATHE
    }
    val pendingBreathe = PendingIntent.getBroadcast(
        context,
        2,
        breatheIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
    views.setOnClickPendingIntent(R.id.widget_breathe_btn, pendingBreathe)

    // Push initial layout immediately
    appWidgetManager.updateAppWidget(appWidgetId, views)

    // Fetch random affirmation
    GlobalScope.launch {
        try {
            val db = AppDatabase.getDatabase(context)
            val affirmations = db.affirmationDao().getAllAffirmationsSync()
            if (affirmations.isNotEmpty()) {
                val randomQuote = affirmations.random()
                views.setTextViewText(R.id.widget_quote, randomQuote.text)
                appWidgetManager.updateAppWidget(appWidgetId, views)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
