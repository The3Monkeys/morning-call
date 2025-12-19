package com.morningcall.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.util.Calendar

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        Log.d("AlarmReceiver", "Alarm received! Scheduling next day's alarm immediately.")
        scheduleNextAlarm(context)

        Log.d("AlarmReceiver", "Alarm received! Intent: ${intent.action}")

        val prefs = context.getSharedPreferences("MorningCallPrefs", Context.MODE_PRIVATE)
        val excludeWeekends = prefs.getBoolean("exclude_weekends", true)
        val excludeHolidays = prefs.getBoolean("exclude_holidays", true)

        val today = Calendar.getInstance()
        Log.d("AlarmReceiver", "Current time: ${today.time}")

        if (excludeWeekends) {
            val dayOfWeek = today.get(Calendar.DAY_OF_WEEK)
            if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
                Log.d("AlarmReceiver", "Weekend detected, skipping alarm")
                // scheduleNextAlarm(context) // Already done at the top
                return
            }
        }

        if (excludeHolidays) {
            val jurisdictionCode = prefs.getString("jurisdiction_code", HolidayManager.DEFAULT_JURISDICTION_CODE) ?: HolidayManager.DEFAULT_JURISDICTION_CODE
            val ignoredHolidaysSet = prefs.getStringSet("ignored_holidays_$jurisdictionCode", emptySet()) ?: emptySet()
            
            val holidayManager = HolidayManager()
            if (holidayManager.isHoliday(today, jurisdictionCode, ignoredHolidaysSet)) {
                Log.d("AlarmReceiver", "Holiday detected, skipping alarm")
                // scheduleNextAlarm(context) // Already done at the top
                return
            }
        }

        // Start the AlarmActivity to show the UI
        Log.d("AlarmReceiver", "Starting AlarmActivity")
        val activityIntent = Intent(context, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        context.startActivity(activityIntent)

        // Start alarm service to play sound
        Log.d("AlarmReceiver", "Starting alarm service")
        val serviceIntent = Intent(context, AlarmService::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.startForegroundService(serviceIntent)
        } else {
            context.startService(serviceIntent)
        }

        // scheduleNextAlarm(context) // Moved to the top
    }

    private fun scheduleNextAlarm(context: Context) {
        Log.d("AlarmReceiver", "Scheduling next alarm")
        val scheduler = AlarmScheduler(context)
        scheduler.scheduleNextAlarm()
    }
}