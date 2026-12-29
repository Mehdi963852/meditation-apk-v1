package com.example.meditationtimer

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
        }

        val startBtn = Button(this).apply {
            text = "شروع تایمر ۸ ساعته (۳ فاز)"
            setOnClickListener {
                val intent = Intent(this@MainActivity, MeditationTimerService::class.java)
                ContextCompat.startForegroundService(this@MainActivity, intent)
            }
        }

        val stopBtn = Button(this).apply {
            text = "توقف تایمر"
            setOnClickListener {
                val intent = Intent(this@MainActivity, MeditationTimerService::class.java).apply {
                    action = "STOP"
                }
                startService(intent)
            }
        }

        layout.addView(startBtn)
        layout.addView(stopBtn)
        setContentView(layout)
    }
}
