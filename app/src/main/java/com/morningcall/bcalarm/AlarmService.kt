package com.morningcall.bcalarm

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import java.io.IOException

class AlarmService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private lateinit var audioFocusManager: AudioFocusManager
    private lateinit var vibrator: Vibrator
    private val NOTIFICATION_CHANNEL_ID = "alarm_channel_critical"
    private val NOTIFICATION_ID = 1002
    private val SERVICE_ID = 1003

    override fun onCreate() {
        super.onCreate()
        audioFocusManager = AudioFocusManager(this)
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        createNotificationChannel()
    }

    companion object {
        const val ACTION_DISMISS = "ACTION_DISMISS"
        const val ACTION_SNOOZE = "ACTION_SNOOZE"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d("AlarmService", "Alarm service started with action: ${intent?.action}")

        if (intent?.action == ACTION_DISMISS) {
            stopSelf()
            return START_NOT_STICKY
        } else if (intent?.action == ACTION_SNOOZE) {
            // Stop current alarm
            stopSelf()
            
            // Schedule snoozed alarm
            val scheduler = AlarmScheduler(this)
            val calendar = java.util.Calendar.getInstance().apply {
                add(java.util.Calendar.MINUTE, 5)
            }
            scheduler.scheduleDailyAlarm(
                calendar.get(java.util.Calendar.HOUR_OF_DAY),
                calendar.get(java.util.Calendar.MINUTE)
            )
            return START_NOT_STICKY
        }

        // Start as foreground service
        val notification = createNotification()
        startForeground(SERVICE_ID, notification)

        // Force Pop-up if permission granted
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && Settings.canDrawOverlays(this)) {
            Log.d("AlarmService", "Overlay permission granted, forcing activity start")
            val activityIntent = Intent(this, AlarmActivity::class.java)
            activityIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(activityIntent)
        }

        // Request audio focus and start alarm
        requestAudioFocusAndPlay()

        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Alarm Notifications",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for alarm events"
                enableVibration(true)
                setSound(null, null) // We'll handle sound ourselves
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        // Create Full Screen Intent
        val fullScreenIntent = Intent(this, AlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val fullScreenPendingIntent = android.app.PendingIntent.getActivity(
            this,
            0,
            fullScreenIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        // Create Dismiss Action
        val dismissIntent = Intent(this, AlarmService::class.java).apply {
            action = ACTION_DISMISS
        }
        val dismissPendingIntent = android.app.PendingIntent.getService(
            this,
            1,
            dismissIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        // Create Snooze Action
        val snoozeIntent = Intent(this, AlarmService::class.java).apply {
            action = ACTION_SNOOZE
        }
        val snoozePendingIntent = android.app.PendingIntent.getService(
            this,
            2,
            snoozeIntent,
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Morning Call Alarm")
            .setContentText("Alarm is ringing")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Dismiss", dismissPendingIntent)
            .addAction(android.R.drawable.ic_lock_idle_alarm, "Snooze", snoozePendingIntent)
            .setOngoing(true)
            .build()
    }

    private fun requestAudioFocusAndPlay() {
        val focusGranted = audioFocusManager.requestAudioFocus(object : AudioFocusManager.AudioFocusCallback {
            override fun onAudioFocusGranted() {
                playAlarmSound()
                startVibration()
            }

            override fun onAudioFocusLost() {
                stopAlarm()
                stopSelf()
            }
        })

        if (!focusGranted) {
            // Fallback: try to play anyway
            Log.w("AlarmService", "Audio focus not granted, attempting to play anyway")
            playAlarmSound()
            startVibration()
        }
    }

    private fun playAlarmSound() {
        try {
            // Get selected alarm tone from preferences
            val prefs = getSharedPreferences("MorningCallPrefs", Context.MODE_PRIVATE)
            val customTone = prefs.getString("alarm_tone_uri", null)

            val alarmUri: Uri = if (customTone != null) {
                Uri.parse(customTone)
            } else {
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }

            mediaPlayer = MediaPlayer().apply {
                setDataSource(this@AlarmService, alarmUri)

                val audioAttributes = AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setLegacyStreamType(AudioManager.STREAM_ALARM)
                    .build()

                setAudioAttributes(audioAttributes)
                setLooping(true)

                setOnPreparedListener {
                    Log.d("AlarmService", "MediaPlayer prepared, starting playback")
                    start()
                }

                setOnErrorListener { mp, what, extra ->
                    Log.e("AlarmService", "MediaPlayer error: what=$what, extra=$extra")
                    stopSelf()
                    true
                }

                prepareAsync()
            }

            Log.d("AlarmService", "Alarm sound playback initiated with URI: $alarmUri")

        } catch (e: IOException) {
            Log.e("AlarmService", "Failed to play alarm sound", e)
            // Fallback to notification sound
            try {
                val fallbackUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                mediaPlayer = MediaPlayer.create(this, fallbackUri)
                mediaPlayer?.isLooping = true
                mediaPlayer?.start()
            } catch (fallbackException: Exception) {
                Log.e("AlarmService", "Even fallback sound failed", fallbackException)
            }
        } catch (e: Exception) {
            Log.e("AlarmService", "Unexpected error playing alarm sound", e)
        }
    }

    private fun startVibration() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val vibrationEffect = VibrationEffect.createWaveform(
                    longArrayOf(0, 1000, 500, 1000, 500, 1000),
                    0
                )
                vibrator.vibrate(vibrationEffect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(longArrayOf(0, 1000, 500, 1000, 500, 1000), 0)
            }
            Log.d("AlarmService", "Vibration started")
        } catch (e: Exception) {
            Log.e("AlarmService", "Failed to start vibration", e)
        }
    }

    private fun stopVibration() {
        try {
            vibrator.cancel()
            Log.d("AlarmService", "Vibration stopped")
        } catch (e: Exception) {
            Log.e("AlarmService", "Error stopping vibration", e)
        }
    }

    private fun stopAlarm() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.release()
            }
            mediaPlayer = null
            stopVibration()
            audioFocusManager.abandonAudioFocus()
            Log.d("AlarmService", "Alarm stopped and MediaPlayer released")
        } catch (e: Exception) {
            Log.e("AlarmService", "Error stopping alarm", e)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        stopAlarm()
        Log.d("AlarmService", "Service destroyed")
    }
}