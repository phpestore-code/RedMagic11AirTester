package com.example.mychatgptlimit

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class LimitOverlayService : Service() {
    private var window: WindowManager? = null
    private var panel: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (panel != null) return START_STICKY
        window = getSystemService(WINDOW_SERVICE) as WindowManager
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(7, 5, 7, 5)
            background = GradientDrawable().apply {
                setColor(0xCC172638.toInt())
                cornerRadius = 18f
                setStroke(1, 0x55FFFFFF)
            }
        }
        val icon = TextView(this).apply {
            text = "◉"
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setTypeface(null, Typeface.BOLD)
            setPadding(2, 0, 5, 0)
        }
        root.addView(icon, LinearLayout.LayoutParams(22, 26))
        root.addView(makeBar("75%", 0xFF69D5A0.toInt()))
        root.addView(makeBar("42%", 0xFFF0CA70.toInt()))
        root.setOnClickListener {
            val launch = packageManager.getLaunchIntentForPackage(packageName)
            launch?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            if (launch != null) startActivity(launch)
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            android.graphics.PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = getSharedPreferences("limits", MODE_PRIVATE).getInt("overlay_x", 86)
            y = 2
        }
        window?.addView(root, params)
        panel = root
        return START_STICKY
    }

    private fun makeBar(label: String, color: Int): LinearLayout {
        val col = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(3, 0, 3, 0)
        }
        val text = TextView(this).apply {
            this.text = label
            textSize = 8f
            setTextColor(color)
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        val track = android.view.View(this).apply {
            background = GradientDrawable().apply {
                setColor(0x66888888)
                cornerRadius = 8f
            }
        }
        val fill = android.view.View(this).apply {
            background = GradientDrawable().apply {
                setColor(color)
                cornerRadius = 8f
            }
        }
        col.addView(text, LinearLayout.LayoutParams(38, 11))
        val bar = android.widget.FrameLayout(this)
        bar.addView(track, android.widget.FrameLayout.LayoutParams(38, 4))
        bar.addView(fill, android.widget.FrameLayout.LayoutParams(28, 4))
        col.addView(bar)
        return col
    }

    override fun onDestroy() {
        panel?.let { window?.removeView(it) }
        panel = null
        super.onDestroy()
    }
}