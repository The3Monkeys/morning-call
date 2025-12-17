package com.morningcall.bcalarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("BootReceiver", "Boot completed received")

        val prefs = context.getSharedPreferences("MorningCallPrefs", Context.MODE_PRIVATE)
        val isEnabled = prefs.getBoolean("alarm_enabled", false)

        if (isEnabled) {
            val scheduler = AlarmScheduler(context)
            scheduler.scheduleNextAlarm()
            Log.d("BootReceiver", "Alarm rescheduled after boot")
        }
    }
}