package com.example.tawbaapp.classes

data class PrayerAlarm(
    val prayerName : String,
    val triggerAtMillis : Long,
    val requestCode : Int
)