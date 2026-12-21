package com.example.mychatgptlimit

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color

class ChatActivity : Activity() {
    private lateinit var chat: WebView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(13, 22, 34)) }
        val header = TextView(this).apply {
            text = "‹   My ChatGPT Limit 3.0     ChatGPT"
            textSize = 17f
            setTextColor(Color.WHITE)
            setPadding(18, 18, 18, 18)
            setOnClickListener { finish() }
        }
        chat = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadsImagesAutomatically = true
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
        }
        root.addView(header, LinearLayout.LayoutParams(-1, -2))
        root.addView(chat, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)
        chat.loadUrl("https://chatgpt.com/")
    }
    override fun onBackPressed() {
        if (::chat.isInitialized && chat.canGoBack()) chat.goBack() else super.onBackPressed()
    }
    override fun onDestroy() {
        if (::chat.isInitialized) { chat.stopLoading(); chat.destroy() }
        super.onDestroy()
    }
}