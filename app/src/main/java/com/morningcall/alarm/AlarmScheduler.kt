package com.morningcall.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import java.util.*

class AlarmScheduler(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val prefs = context.getSharedPreferences("MorningCallPrefs", Context.MODE_PRIVATE)

    fun scheduleDailyAlarm(hour: Int, minute: Int) {
        Log.d("AlarmScheduler", "scheduleDailyAlarm called with hour=$hour, minute=$minute")

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                Log.d("AlarmScheduler", "Alarm time is in the past, scheduling for tomorrow")
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        Log.d("AlarmScheduler", "Scheduling alarm for: ${calendar.time} (timestamp: ${calendar.timeInMillis})")
        Log.d("AlarmScheduler", "Current time: ${Date()} (timestamp: ${System.currentTimeMillis()})")

        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    Log.e("AlarmScheduler", "Cannot schedule exact alarms - permission denied")
                    return
                }
            }

            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )

            Log.d("AlarmScheduler", "✅ Alarm successfully scheduled for ${calendar.time}")
        } catch (e: SecurityException) {
            Log.e("AlarmScheduler", "❌ Security exception when scheduling alarm", e)
        }
    }

    fun scheduleNextAlarm() {
        val hour = prefs.getInt("alarm_hour", -1)
        val minute = prefs.getInt("alarm_minute", -1)
        val isEnabled = prefs.getBoolean("alarm_enabled", false)

        if (isEnabled && hour != -1 && minute != -1) {
            val nextValidDate = getNextValidAlarmDate(hour, minute)
            scheduleAlarmForDate(nextValidDate)
        }
    }

    private fun getNextValidAlarmDate(hour: Int, minute: Int): Calendar {
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        while (!isValidAlarmDate(calendar)) {
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        return calendar
    }

    private fun isValidAlarmDate(calendar: Calendar): Boolean {
        val excludeWeekends = prefs.getBoolean("exclude_weekends", true)
        val excludeHolidays = prefs.getBoolean("exclude_holidays", true)

        if (excludeWeekends) {
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
                return false
            }
        }

        if (excludeHolidays) {
            val jurisdictionCode = prefs.getString("jurisdiction_code", HolidayManager.DEFAULT_JURISDICTION_CODE) ?: HolidayManager.DEFAULT_JURISDICTION_CODE
            val ignoredHolidaysSet = prefs.getStringSet("ignored_holidays_$jurisdictionCode", emptySet()) ?: emptySet()
            
            val holidayManager = HolidayManager()
            if (holidayManager.isHoliday(calendar, jurisdictionCode, ignoredHolidaysSet)) {
                return false
            }
        }

        return true
    }

    private fun scheduleAlarmForDate(calendar: Calendar) {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    Log.e("AlarmScheduler", "Cannot schedule exact alarms")
                    return
                }
            }

            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                calendar.timeInMillis,
                pendingIntent
            )

            Log.d("AlarmScheduler", "Next alarm scheduled for ${calendar.time}")
        } catch (e: SecurityException) {
            Log.e("AlarmScheduler", "Security exception when scheduling alarm", e)
        }
    }

    fun cancelAlarm() {
        val intent = Intent(context, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
        Log.d("AlarmScheduler", "Alarm cancelled")
    }

    fun getNextAlarmTime(): Calendar? {
        val hour = prefs.getInt("alarm_hour", -1)
        val minute = prefs.getInt("alarm_minute", -1)
        val isEnabled = prefs.getBoolean("alarm_enabled", false)

        if (isEnabled && hour != -1 && minute != -1) {
            return getNextValidAlarmDate(hour, minute)
        }
        return null
    }

    companion object {
        private const val ALARM_REQUEST_CODE = 1001
    }
}