package com.example.meditationtimer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import androidx.core.app.NotificationCompat

class MeditationTimerService : Service() {

    private val handler = Handler(Looper.getMainLooper())
    private var wakeLock: PowerManager.WakeLock? = null
    private var currentPhase = 0
    private val phaseDurationsMs = longArrayOf(
        3 * 60 * 60 * 1000L, // فاز ۱: ۳ ساعت
        3 * 60 * 60 * 1000L, // فاز ۲: ۳ ساعت
        2 * 60 * 60 * 1000L  // فاز ۳: ۲ ساعت (جمعاً ۸ ساعت)
    )

    private val phaseRunnable = object : Runnable {
        override fun run() {
            playPhaseChime()
            currentPhase++
            if (currentPhase < phaseDurationsMs.size) {
                updateNotification("در حال اجرا - فاز ${currentPhase + 1} از ۳")
                handler.postDelayed(this, phaseDurationsMs[currentPhase])
            } else {
                updateNotification("مدیتیشن ۸ ساعته تمام شد")
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MeditationTimer::WakeLock")
        wakeLock?.acquire(9 * 60 * 60 * 1000L)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") {
            handler.removeCallbacks(phaseRunnable)
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        currentPhase = 0
        startForeground(1, buildNotification("شروع فاز ۱ از ۳ (مجموع ۸ ساعت)"))
        handler.removeCallbacks(phaseRunnable)
        handler.postDelayed(phaseRunnable, phaseDurationsMs[0])
        return START_STICKY
    }

    private fun playPhaseChime() {
        try {
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            val ringtone = RingtoneManager.getRingtone(applicationContext, uri)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                ringtone.audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            }
            ringtone.play()
        } catch (_: Exception) {
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "meditation_channel",
                "تایمر مدیتیشن",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(text: String): Notification {
        return NotificationCompat.Builder(this, "meditation_channel")
            .setContentTitle("Meditation Timer")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setOngoing(true)
            .build()
    }

    private fun updateNotification(text: String) {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(1, buildNotification(text))
    }

    override fun onDestroy() {
        handler.removeCallbacks(phaseRunnable)
        if (wakeLock?.isHeld == true) {
            wakeLock?.release()
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
