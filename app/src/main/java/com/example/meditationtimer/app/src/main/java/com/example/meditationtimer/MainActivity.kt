package com.example.meditationtimer

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }

        val webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#0B0D12"))
            webViewClient = WebViewClient()
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            addJavascriptInterface(Bridge(), "AndroidBridge")
            loadUrl("file:///android_asset/timer.html")
        }

        setContentView(webView)
    }

    inner class Bridge {
        @JavascriptInterface
        fun startService() {
            runOnUiThread {
                val intent = Intent(this@MainActivity, MeditationTimerService::class.java)
                ContextCompat.startForegroundService(this@MainActivity, intent)
            }
        }

        @JavascriptInterface
        fun onPhaseChange(phaseName: String) {
            runOnUiThread {
                val intent = Intent(this@MainActivity, MeditationTimerService::class.java).apply {
                    putExtra("phase_name", phaseName)
                }
                ContextCompat.startForegroundService(this@MainActivity, intent)
            }
        }
    }
}
