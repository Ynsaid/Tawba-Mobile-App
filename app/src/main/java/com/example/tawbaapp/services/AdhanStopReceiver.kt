package com.example.tawbaapp.services


import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AdhanStopReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        context.stopService(
            Intent(
                context,
                AdhanPlaybackService::class.java
            )
        )
    }
}