package com.example.mychatgptlimit

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

class ResetReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val label = intent.getStringExtra("label") ?: "лимита"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(NotificationChannel("limits", "Лимиты", NotificationManager.IMPORTANCE_DEFAULT))
        val notification = NotificationCompat.Builder(context, "limits")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("My ChatGPT Limit")
            .setContentText("Время сброса $label. Обнови остаток лимита в приложении.")
            .setAutoCancel(true)
            .build()
        manager.notify(if (label == "дневного") 3101 else 3102, notification)
    }
}
