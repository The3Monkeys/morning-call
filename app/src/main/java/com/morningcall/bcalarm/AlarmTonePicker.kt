package com.morningcall.bcalarm

import android.app.Activity
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class AlarmTonePicker(private val activity: AppCompatActivity) {

    private var toneSelectedCallback: ((Uri?) -> Unit)? = null

    private val ringtonePickerLauncher = activity.registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val uri: Uri? = result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            toneSelectedCallback?.invoke(uri)
        } else {
            toneSelectedCallback?.invoke(null)
        }
    }

    fun showTonePicker(currentToneUri: Uri? = null, callback: (Uri?) -> Unit) {
        toneSelectedCallback = callback

        val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
            putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
            putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select Alarm Tone")
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
            putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
            putExtra(RingtoneManager.EXTRA_RINGTONE_EXISTING_URI, currentToneUri)
        }

        ringtonePickerLauncher.launch(intent)
    }

    companion object {
        fun getToneName(activity: AppCompatActivity, uri: Uri?): String {
            return try {
                if (uri == null) {
                    "Default Alarm"
                } else {
                    val ringtone = RingtoneManager.getRingtone(activity, uri)
                    ringtone?.getTitle(activity) ?: "Unknown Tone"
                }
            } catch (e: Exception) {
                "Unknown Tone"
            }
        }
    }
}