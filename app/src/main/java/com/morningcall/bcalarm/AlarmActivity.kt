package com.morningcall.bcalarm

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.morningcall.bcalarm.databinding.ActivityAlarmBinding
import java.util.Calendar

class AlarmActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAlarmBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Ensure alarm shows over lock screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                        WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
            )
        }

        binding = ActivityAlarmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupUI()
    }

    private fun setupUI() {
        binding.btnDismiss.setOnClickListener {
            dismissAlarm()
        }

        binding.btnSnooze.setOnClickListener {
            snoozeAlarm()
        }
    }

    private fun dismissAlarm() {
        // Stop the alarm service
        val serviceIntent = Intent(this, AlarmService::class.java)
        stopService(serviceIntent)

        // Finish the activity
        finish()
    }

    private fun snoozeAlarm() {
        // Stop the current alarm service
        val serviceIntent = Intent(this, AlarmService::class.java)
        stopService(serviceIntent)

        // Schedule a new alarm for 5 minutes in the future
        val scheduler = AlarmScheduler(this)
        val calendar = Calendar.getInstance().apply {
            add(Calendar.MINUTE, 5)
        }
        scheduler.scheduleDailyAlarm(
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE)
        )

        Toast.makeText(this, "Alarm snoozed for 5 minutes", Toast.LENGTH_SHORT).show()
        finish()
    }

    override fun onBackPressed() {
        // Prevent accidental dismissal by disabling the back button
        Toast.makeText(this, "Use Dismiss or Snooze buttons", Toast.LENGTH_SHORT).show()
    }
}