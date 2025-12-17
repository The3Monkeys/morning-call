package com.morningcall.bcalarm

import android.content.Context
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.AudioAttributes
import android.os.Build
import android.util.Log

class AudioFocusManager(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var focusRequest: AudioFocusRequest? = null
    private var audioFocusRequested = false

    interface AudioFocusCallback {
        fun onAudioFocusGranted()
        fun onAudioFocusLost()
    }

    fun requestAudioFocus(callback: AudioFocusCallback): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            requestAudioFocusOreo(callback)
        } else {
            requestAudioFocusLegacy(callback)
        }
    }

    private fun requestAudioFocusOreo(callback: AudioFocusCallback): Boolean {
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE)
            .setAudioAttributes(audioAttributes)
            .setAcceptsDelayedFocusGain(true)
            .setOnAudioFocusChangeListener { focusChange ->
                when (focusChange) {
                    AudioManager.AUDIOFOCUS_GAIN -> {
                        Log.d("AudioFocusManager", "Audio focus gained")
                        callback.onAudioFocusGranted()
                    }
                    AudioManager.AUDIOFOCUS_LOSS,
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                        Log.d("AudioFocusManager", "Audio focus lost: $focusChange")
                        callback.onAudioFocusLost()
                    }
                }
            }
            .build()

        val result = audioManager.requestAudioFocus(focusRequest!!)
        val focusGranted = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED

        if (focusGranted) {
            audioFocusRequested = true
            callback.onAudioFocusGranted()
        }

        Log.d("AudioFocusManager", "Audio focus request result: $result, granted: $focusGranted")
        return focusGranted
    }

    private fun requestAudioFocusLegacy(callback: AudioFocusCallback): Boolean {
        val result = audioManager.requestAudioFocus(
            { focusChange ->
                when (focusChange) {
                    AudioManager.AUDIOFOCUS_GAIN -> {
                        Log.d("AudioFocusManager", "Audio focus gained (legacy)")
                        callback.onAudioFocusGranted()
                    }
                    AudioManager.AUDIOFOCUS_LOSS,
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT,
                    AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                        Log.d("AudioFocusManager", "Audio focus lost (legacy): $focusChange")
                        callback.onAudioFocusLost()
                    }
                }
            },
            AudioManager.STREAM_ALARM,
            AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_EXCLUSIVE
        )

        val focusGranted = result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED

        if (focusGranted) {
            audioFocusRequested = true
            callback.onAudioFocusGranted()
        }

        Log.d("AudioFocusManager", "Audio focus request result (legacy): $result, granted: $focusGranted")
        return focusGranted
    }

    fun abandonAudioFocus() {
        if (!audioFocusRequested) return

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && focusRequest != null) {
                audioManager.abandonAudioFocusRequest(focusRequest!!)
            } else {
                audioManager.abandonAudioFocus(null)
            }
            audioFocusRequested = false
            Log.d("AudioFocusManager", "Audio focus abandoned")
        } catch (e: Exception) {
            Log.e("AudioFocusManager", "Error abandoning audio focus", e)
        }
    }

    fun setAlarmVolume(maxVolume: Boolean = true) {
        try {
            val alarmStream = AudioManager.STREAM_ALARM
            val maxVolumeIndex = audioManager.getStreamMaxVolume(alarmStream)
            val targetVolume = if (maxVolume) maxVolumeIndex else (maxVolumeIndex * 0.8).toInt()

            audioManager.setStreamVolume(alarmStream, targetVolume, 0)
            Log.d("AudioFocusManager", "Set alarm volume to $targetVolume/$maxVolumeIndex")
        } catch (e: Exception) {
            Log.e("AudioFocusManager", "Error setting alarm volume", e)
        }
    }

    fun isDoNotDisturbEnabled(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
            notificationManager.currentInterruptionFilter != android.app.NotificationManager.INTERRUPTION_FILTER_ALL
        } else {
            false
        }
    }

    fun requestDoNotDisturbAccess() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            try {
                val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
                if (!notificationManager.isNotificationPolicyAccessGranted) {
                    val intent = android.content.Intent(android.provider.Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
                    intent.flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                    context.startActivity(intent)
                }
            } catch (e: Exception) {
                Log.e("AudioFocusManager", "Error requesting DND access", e)
            }
        }
    }
}