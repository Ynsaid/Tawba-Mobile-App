package com.example.tawbaapp.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        if (
            intent.action !=
            ACTION_PLAY_ADHAN
        ) {
            Log.d("PrayerAlarmReceiver", "Received unknown action: ${intent.action}")
            return
        }

        val prayerName = intent.getStringExtra(
            EXTRA_PRAYER_NAME
        ) ?: "الصلاة"

        Log.d("PrayerAlarmReceiver", "Alarm received for prayer: $prayerName")

        val serviceIntent = Intent(
            context,
            AdhanPlaybackService::class.java
        ).apply {
            putExtra(
                EXTRA_PRAYER_NAME,
                prayerName
            )
        }

        try {
            ContextCompat.startForegroundService(
                context,
                serviceIntent
            )
            Log.d("PrayerAlarmReceiver", "Successfully started AdhanPlaybackService for $prayerName")
        } catch (e: Exception) {
            Log.e("PrayerAlarmReceiver", "Failed to start AdhanPlaybackService for $prayerName", e)
        }
    }

    companion object {
        const val ACTION_PLAY_ADHAN =
            "com.example.tawbaapp.ACTION_PLAY_ADHAN"

        const val EXTRA_PRAYER_NAME =
            "EXTRA_PRAYER_NAME"
    }
}
