package com.example.tawbaapp.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.tawbaapp.R
import androidx.core.net.toUri

class AdhanPlaybackService : Service() {

    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate() {
        super.onCreate()
        Log.d("AdhanPlaybackService", "Service onCreate")
        createNotificationChannel()
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        val prayerName = intent?.getStringExtra(
            PrayerAlarmReceiver.EXTRA_PRAYER_NAME
        ) ?: "الصلاة"

        Log.d("AdhanPlaybackService", "Service onStartCommand for prayer: $prayerName")

        startForeground(
            NOTIFICATION_ID,
            createNotification(prayerName)
        )

        playAdhan()

        return START_NOT_STICKY
    }

    private fun playAdhan() {
        releasePlayer()

        try {
            Log.d("AdhanPlaybackService", "Initializing MediaPlayer for adhan playback (path: $ADHAN_ASSET_PATH)")
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(
                            AudioAttributes.USAGE_ALARM
                        )
                        .setContentType(
                            AudioAttributes.CONTENT_TYPE_MUSIC
                        )
                        .build()
                )

                setDataSource(applicationContext, ADHAN_ASSET_PATH.toUri())
                prepare()
                start()
                Log.d("AdhanPlaybackService", "Adhan playback started successfully")

                setOnCompletionListener {
                    Log.d("AdhanPlaybackService", "Adhan playback completed")
                    stopSelf()
                }

                setOnErrorListener { _, what, extra ->
                    Log.e("AdhanPlaybackService", "MediaPlayer error: what=$what, extra=$extra")
                    stopSelf()
                    true
                }
            }
        } catch (e: Exception) {
            Log.e("AdhanPlaybackService", "Failed to play adhan sound file from res/raw/adhan", e)
            stopSelf()
        }
    }

    private fun createNotificationChannel() {
        if (
            Build.VERSION.SDK_INT <
            Build.VERSION_CODES.O
        ) {
            return
        }

        val channel = NotificationChannel(
            CHANNEL_ID,
            "تنبيهات الصلاة",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "تنبيه عند دخول وقت الصلاة"
            setSound(null, null)
        }

        val manager = getSystemService(
            NotificationManager::class.java
        )

        manager.createNotificationChannel(channel)
    }

    private fun createNotification(
        prayerName: String,
    ): Notification {
        val stopIntent = Intent(
            this,
            AdhanStopReceiver::class.java
        )

        val stopPendingIntent = PendingIntent.getBroadcast(
            this,
            1001,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(
            this,
            CHANNEL_ID
        )
            .setContentTitle("حان وقت $prayerName")
            .setContentText("اضغط لإيقاف الأذان")
            .setSmallIcon(R.drawable.getup_svg_icon)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(
                0,
                "إيقاف",
                stopPendingIntent
            )
            .build()
    }

    private fun releasePlayer() {
        mediaPlayer?.run {
            try {
                if (isPlaying) {
                    stop()
                }
            } catch (_: Exception) {
            }

            release()
        }

        mediaPlayer = null
        Log.d("AdhanPlaybackService", "MediaPlayer released")
    }

    override fun onDestroy() {
        Log.d("AdhanPlaybackService", "Service onDestroy")
        releasePlayer()
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    companion object {
        const val CHANNEL_ID = "prayer_alarm_channel"
        const val NOTIFICATION_ID = 2001

        const val ADHAN_ASSET_PATH =
            "android.resource://com.example.tawbaapp/raw/adhan"
    }
}
