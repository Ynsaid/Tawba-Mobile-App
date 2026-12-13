package com.example.tawbaapp.services

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AdhanStopReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        Log.d("AdhanStopReceiver", "AdhanStopReceiver received stop action, stopping AdhanPlaybackService")
        val serviceIntent = Intent(
            context,
            AdhanPlaybackService::class.java
        )
        context.stopService(serviceIntent)
    }
}
