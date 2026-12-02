package com.example.tawbaapp.services

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class PrayerAlarmScheduler(
    private val context: Context
) {

    private val alarmManager =
        context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

    @RequiresApi(Build.VERSION_CODES.O)
    fun schedulePrayerAlarm(
        prayerName: String,
        prayerTime: ZonedDateTime
    ) {
        val triggerAtMillis = prayerTime
            .toInstant()
            .toEpochMilli()

        if (triggerAtMillis <= System.currentTimeMillis()) {
            Log.d("PrayerAlarmScheduler", "Skipped scheduling $prayerName: time is in the past ($triggerAtMillis)")
            return
        }

        val requestCode = createRequestCode(
            prayerName,
            prayerTime
        )

        val intent = Intent(
            context,
            PrayerAlarmReceiver::class.java
        ).apply {
            action = PrayerAlarmReceiver.ACTION_PLAY_ADHAN
            putExtra(
                PrayerAlarmReceiver.EXTRA_PRAYER_NAME,
                prayerName
            )
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val canScheduleExact = if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        ) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canScheduleExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
            Log.d("PrayerAlarmScheduler", "Scheduled exact alarm for $prayerName at $prayerTime (millis: $triggerAtMillis)")
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
            Log.d("PrayerAlarmScheduler", "Scheduled inexact alarm for $prayerName at $prayerTime (millis: $triggerAtMillis)")
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun cancelPrayerAlarm(
        prayerName: String,
        prayerTime: ZonedDateTime
    ) {
        val requestCode = createRequestCode(
            prayerName,
            prayerTime
        )

        val intent = Intent(
            context,
            PrayerAlarmReceiver::class.java
        )

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        Log.d("PrayerAlarmScheduler", "Cancelled alarm for $prayerName")
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createRequestCode(
        prayerName: String,
        prayerTime: ZonedDateTime
    ): Int {
        val timeText = prayerTime.format(
            DateTimeFormatter.ofPattern(
                "yyyyMMddHHmm"
            )
        )

        return "$prayerName-$timeText".hashCode()
    }
}
