package com.example.mychatgptlimit

import android.Manifest

import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.content.pm.PackageManager
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.app.NotificationCompat

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.addJavascriptInterface(object {
            @JavascriptInterface fun openChatGPT() {
                runOnUiThread { startActivity(Intent(this@MainActivity, ChatActivity::class.java)) }
            }
            @JavascriptInterface fun enableOverlay() {
                runOnUiThread {
                    if (!Settings.canDrawOverlays(this@MainActivity)) {
                        startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                    } else startService(Intent(this@MainActivity, LimitOverlayService::class.java))
                }
            }
            @JavascriptInterface fun setOverlayPosition(x: Int, y: Int) {
                getSharedPreferences("limits", MODE_PRIVATE).edit()
                    .putInt("overlay_x", x.coerceIn(0, 900))
                    .putInt("overlay_y", y.coerceIn(0, 120)).apply()
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    stopService(Intent(this@MainActivity, LimitOverlayService::class.java))
                    startService(Intent(this@MainActivity, LimitOverlayService::class.java))
                }
            }
            @JavascriptInterface fun updateLimits(daily: Int, weekly: Int) {
                getSharedPreferences("limits", MODE_PRIVATE).edit().putInt("daily", daily.coerceIn(0,100)).putInt("weekly", weekly.coerceIn(0,100)).apply()
                LimitWidgetProvider.updateAll(this@MainActivity)
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    stopService(Intent(this@MainActivity, LimitOverlayService::class.java))
                    startService(Intent(this@MainActivity, LimitOverlayService::class.java))
                }
            }
            @JavascriptInterface fun requestNotifications() {
                if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    runOnUiThread { requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 301) }
                }
            }
            @JavascriptInterface fun notify(message: String) {
                runOnUiThread {
                    val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
                    if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel("limits", "Лимиты", NotificationManager.IMPORTANCE_DEFAULT))
                    val notification = NotificationCompat.Builder(this@MainActivity, "limits")
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .setContentTitle("My ChatGPT Limit")
                        .setContentText(message.take(120))
                        .setAutoCancel(true).build()
                    manager.notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
                }
            }
        }, "AndroidBridge")
        web.loadUrl("file:///android_asset/index.html")
        setContentView(web)
    }
}