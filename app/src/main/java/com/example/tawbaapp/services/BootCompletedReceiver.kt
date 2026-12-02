package com.example.tawbaapp.services


import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class BootCompletedReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {
        if (
            intent.action !=
            Intent.ACTION_BOOT_COMPLETED
        ) {
            return
        }

        // يمكن إعادة الجدولة من قاعدة بيانات أو DataStore
        // إذا كانت مواقيت الصلاة محفوظة مسبقًا.
    }
}