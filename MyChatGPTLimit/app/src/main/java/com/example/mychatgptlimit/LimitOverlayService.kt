package com.example.mychatgptlimit

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class LimitOverlayService : Service() {
    private var window: WindowManager? = null
    private var panel: LinearLayout? = null
    private var params: WindowManager.LayoutParams? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        panel?.let { window?.removeView(it) }
        panel = null
        window = getSystemService(WINDOW_SERVICE) as WindowManager
        val prefs = getSharedPreferences("limits", MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(2, 1, 2, 1)
            background = GradientDrawable().apply {
                setColor(0xAA172638.toInt())
                cornerRadius = 9f
            }
        }
        val icon = ImageView(this).apply {
            setImageResource(applicationInfo.icon)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setPadding(1, 1, 2, 1)
        }
        root.addView(icon, LinearLayout.LayoutParams(dp(15), dp(18)))
        root.addView(makeBar("daily", prefs.getInt("daily", 75)))
        root.addView(makeBar("weekly", prefs.getInt("weekly", 42)))
        root.setOnClickListener {
            val launch = packageManager.getLaunchIntentForPackage(packageName)
            launch?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (launch != null) startActivity(launch)
        }
        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            android.graphics.PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = prefs.getInt("overlay_x", 184)
            // Keep the indicator inside the status-bar row, beside the clock.
            // A 23dp offset placed it over the app title on REDMAGIC.
            y = dp(6)
        }
        window?.addView(root, params)
        panel = root
        return START_STICKY
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun makeBar(key: String, percent: Int): LinearLayout {
        val safe = percent.coerceIn(0, 100)
        val color = when {
            safe >= 70 -> 0xFF69D5A0.toInt()
            safe >= 30 -> 0xFFF0CA70.toInt()
            safe >= 10 -> 0xFFF39A62.toInt()
            else -> 0xFFF07880.toInt()
        }
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(2), 0, dp(2), 0)
        }
        val text = TextView(this).apply {
            this.text = "$safe%"
            textSize = 7f
            setTextColor(color)
            setTypeface(null, android.graphics.Typeface.BOLD)
            gravity = Gravity.CENTER
            includeFontPadding = false
        }
        col.addView(text, LinearLayout.LayoutParams(dp(25), dp(9)))
        val bar = FrameLayout(this)
        val track = android.view.View(this).apply {
            background = GradientDrawable().apply {
                setColor(0x66888888)
                cornerRadius = dp(3).toFloat()
            }
        }
        val fill = android.view.View(this).apply {
            background = GradientDrawable().apply {
                setColor(color)
                cornerRadius = dp(3).toFloat()
            }
        }
        bar.addView(track, FrameLayout.LayoutParams(dp(25), dp(3)))
        bar.addView(fill, FrameLayout.LayoutParams(dp(25 * safe / 100), dp(3)))
        col.addView(bar)
        return col
    }

    override fun onDestroy() {
        panel?.let { window?.removeView(it) }
        panel = null
        params = null
        super.onDestroy()
    }
}