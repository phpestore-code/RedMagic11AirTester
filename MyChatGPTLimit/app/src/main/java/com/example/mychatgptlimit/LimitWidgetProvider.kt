package com.example.mychatgptlimit

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class LimitWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        updateAll(context)
    }
    companion object {
        fun updateAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, LimitWidgetProvider::class.java))
            val prefs = context.getSharedPreferences("limits", Context.MODE_PRIVATE)
            val daily = prefs.getInt("daily", 75)
            val weekly = prefs.getInt("weekly", 42)
            ids.forEach { id ->
                val views = RemoteViews(context.packageName, R.layout.limit_widget)
                views.setTextViewText(R.id.widget_daily, "День · $daily%")
                views.setTextViewText(R.id.widget_weekly, "Неделя · $weekly%")
                views.setProgressBar(R.id.widget_daily_bar, 100, daily, false)
                views.setProgressBar(R.id.widget_weekly_bar, 100, weekly, false)
                val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                val pending = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                views.setOnClickPendingIntent(R.id.widget_root, pending)
                manager.updateAppWidget(id, views)
            }
        }
    }
}