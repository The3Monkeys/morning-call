package com.morningcall.alarm

import android.widget.ArrayAdapter
import android.app.TimePickerDialog
import android.view.View
import android.widget.AdapterView
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AlertDialog
import com.morningcall.alarm.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.*
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import android.widget.Spinner

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var alarmScheduler: AlarmScheduler
    private lateinit var tonePicker: AlarmTonePicker
    private var selectedToneUri: Uri? = null
    private lateinit var holidayManager: HolidayManager
    private lateinit var jurisdictionCodes: List<String>
    private lateinit var ignoredHolidays: MutableSet<String>

    private val handler = Handler(Looper.getMainLooper())
    private val updateRunnable = object : Runnable {
        override fun run() {
            updateAlarmCountdown()
            handler.postDelayed(this, 60000) // Update every minute
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sharedPreferences = getSharedPreferences("MorningCallPrefs", Context.MODE_PRIVATE)
        alarmScheduler = AlarmScheduler(this)
        tonePicker = AlarmTonePicker(this)
        holidayManager = HolidayManager()

        // Display app version
        displayAppVersion()

        // Check for Overlay Permission (to allow alarm pop-up)
        checkOverlayPermission()

        setupUI()
        checkExactAlarmPermission()
        loadSavedSettings()
    }

    override fun onResume() {
        super.onResume()
        updateAlarmCountdown()
        handler.post(updateRunnable)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(updateRunnable)
    }

    private fun checkOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            AlertDialog.Builder(this)
                .setTitle("Permission Required")
                .setMessage("To ensure the alarm screen pops up over other apps when the alarm rings, please allow 'Display over other apps'.")
                .setPositiveButton("Grant") { _, _ ->
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                    startActivity(intent)
                }
                .setNegativeButton("Later", null)
                .show()
        }
    }

    private fun displayAppVersion() {
        try {
            val packageInfo = packageManager.getPackageInfo(packageName, 0)
            val versionName = packageInfo.versionName
            val versionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                packageInfo.longVersionCode
            } else {
                packageInfo.versionCode.toLong()
            }

            // Update subtitle to include version
            binding.tvSubtitle.text = "Alarm clock with public holidays exclusion (v$versionName)"
            Log.d("MainActivity", "App version: $versionName ($versionCode)")
        } catch (e: Exception) {
            Log.e("MainActivity", "Error getting app version", e)
        }
    }

    private fun showHolidaysDialog() {
        val savedCode = sharedPreferences.getString("jurisdiction_code", HolidayManager.DEFAULT_JURISDICTION_CODE) ?: HolidayManager.DEFAULT_JURISDICTION_CODE
        val jurisdiction = holidayManager.getJurisdictionByCode(savedCode)
        val jurisdictionName = jurisdiction?.name ?: savedCode
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        
        // Get ALL holidays for the jurisdiction
        val holidays = holidayManager.getHolidays(currentYear, savedCode)
        val jurisdictionCode = savedCode

        if (holidays.isEmpty()) {
            AlertDialog.Builder(this)
                .setTitle("$jurisdictionName Holidays ($currentYear)")
                .setMessage("No holidays found for this jurisdiction.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val holidayNames = holidays.map { it.name }.toTypedArray()
        val holidayDisplayNames = holidays.map { 
            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(it.date.time)
            "${it.name} ($dateStr)"
        }.toTypedArray()

        // Prepare checked state: true if NOT in ignoredHolidays
        val checkedItems = BooleanArray(holidays.size) { index ->
            !ignoredHolidays.contains(holidayNames[index])
        }

        // Temporary set to track changes in the dialog
        val tempIgnored = HashSet(ignoredHolidays)

        AlertDialog.Builder(this)
            .setTitle("$jurisdictionName Holidays ($currentYear)")
            .setMultiChoiceItems(holidayDisplayNames, checkedItems) { _, which, isChecked ->
                val holidayName = holidayNames[which]
                if (isChecked) {
                    tempIgnored.remove(holidayName)
                } else {
                    tempIgnored.add(holidayName)
                }
            }
            .setPositiveButton("OK") { _, _ ->
                ignoredHolidays.clear()
                ignoredHolidays.addAll(tempIgnored)
                saveIgnoredHolidays(jurisdictionCode)
                updateUpcomingHolidayDisplay() // Refresh UI
                Toast.makeText(this, "Holiday preferences saved", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showSettingsDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_settings, null)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Done") { _, _ -> 
                updateUpcomingHolidayDisplay() // Refresh main UI
            }
            .create()

        // Find views in dialog
        val switchAlarm = dialogView.findViewById<com.google.android.material.switchmaterial.SwitchMaterial>(R.id.dialogSwitchAlarm)
        val checkboxWeekends = dialogView.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.dialogCheckboxWeekends)
        val checkboxHolidays = dialogView.findViewById<com.google.android.material.checkbox.MaterialCheckBox>(R.id.dialogCheckboxHolidays)
        val btnShowHolidays = dialogView.findViewById<Button>(R.id.dialogBtnShowHolidays)
        val spinnerJurisdiction = dialogView.findViewById<android.widget.Spinner>(R.id.dialogSpinnerJurisdiction)
        val btnSelectTone = dialogView.findViewById<Button>(R.id.dialogBtnSelectTone)
        val tvSelectedTone = dialogView.findViewById<TextView>(R.id.dialogTvSelectedTone)

        // Initial values
        switchAlarm.isChecked = sharedPreferences.getBoolean("alarm_enabled", false)
        checkboxWeekends.isChecked = sharedPreferences.getBoolean("exclude_weekends", true)
        checkboxHolidays.isChecked = sharedPreferences.getBoolean("exclude_holidays", true)
        
        val toneUriString = sharedPreferences.getString("alarm_tone_uri", null)
        selectedToneUri = if (toneUriString != null) Uri.parse(toneUriString) else null
        tvSelectedTone.text = "Tone: ${AlarmTonePicker.getToneName(this, selectedToneUri)}"

        // Setup Jurisdiction Spinner in dialog
        val jurisdictions = holidayManager.getJurisdictions()
        val names = jurisdictions.map { it.name }
        jurisdictionCodes = jurisdictions.map { it.code }
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, names)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerJurisdiction.adapter = adapter
        
        val savedCode = sharedPreferences.getString("jurisdiction_code", HolidayManager.DEFAULT_JURISDICTION_CODE) ?: HolidayManager.DEFAULT_JURISDICTION_CODE
        val index = jurisdictionCodes.indexOf(savedCode)
        if (index >= 0) spinnerJurisdiction.setSelection(index)

        // Listeners for dialog components
        switchAlarm.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferences.edit().putBoolean("alarm_enabled", isChecked).apply()
            if (isChecked) scheduleAlarm() else cancelAlarm()
        }

        checkboxWeekends.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferences.edit().putBoolean("exclude_weekends", isChecked).apply()
        }

        checkboxHolidays.setOnCheckedChangeListener { _, isChecked ->
            sharedPreferences.edit().putBoolean("exclude_holidays", isChecked).apply()
            updateUpcomingHolidayDisplay()
        }

        spinnerJurisdiction.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val code = jurisdictionCodes[position]
                sharedPreferences.edit().putString("jurisdiction_code", code).apply()
                loadIgnoredHolidays(code)
                updateUpcomingHolidayDisplay()
            }
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }

        btnShowHolidays.setOnClickListener {
            showHolidaysDialog()
        }

        btnSelectTone.setOnClickListener {
            tonePicker.showTonePicker(selectedToneUri) { uri ->
                selectedToneUri = uri
                sharedPreferences.edit().putString("alarm_tone_uri", uri?.toString()).apply()
                tvSelectedTone.text = "Tone: ${AlarmTonePicker.getToneName(this, uri)}"
                Toast.makeText(this, "Alarm tone updated!", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }

    private fun setupUI() {
        binding.apply {
            timePicker.setOnClickListener {
                showTimePicker()
            }

            btnSettings.setOnClickListener {
                showSettingsDialog()
            }
        }
    }

    private fun checkExactAlarmPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val alarmManager = getSystemService(ALARM_SERVICE) as android.app.AlarmManager
            if (!alarmManager.canScheduleExactAlarms()) {
                Intent().also { intent ->
                    intent.action = Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM
                    startActivity(intent)
                }
            }
        }
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        TimePickerDialog(
            this,
            { _, selectedHour, selectedMinute ->
                binding.tvSelectedTime.text = String.format("%02d:%02d", selectedHour, selectedMinute)
                binding.tvSelectedTime.tag = Pair(selectedHour, selectedMinute)
                
                // Save immediately so countdown logic can find it
                sharedPreferences.edit()
                    .putInt("alarm_hour", selectedHour)
                    .putInt("alarm_minute", selectedMinute)
                    .apply()

                // If alarm is enabled, reschedule immediately
                if (sharedPreferences.getBoolean("alarm_enabled", false)) {
                    scheduleAlarm()
                } else {
                    updateAlarmCountdown()
                }
            },
            hour,
            minute,
            true
        ).show()
    }

    private fun scheduleAlarm() {
        val timePair = binding.tvSelectedTime.tag as? Pair<*, *> 
        if (timePair != null) {
            val hour = timePair.first as Int
            val minute = timePair.second as Int

            alarmScheduler.scheduleDailyAlarm(hour, minute)
            
            // Save immediately so countdown logic can find it
            sharedPreferences.edit()
                .putInt("alarm_hour", hour)
                .putInt("alarm_minute", minute)
                .apply()

            updateAlarmCountdown()
            val formattedTime = String.format("%02d:%02d", hour, minute)
            Toast.makeText(this, "Alarm scheduled for $formattedTime", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Please select a time", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cancelAlarm() {
        alarmScheduler.cancelAlarm()
        updateAlarmCountdown()
        Toast.makeText(this, "Alarm cancelled", Toast.LENGTH_SHORT).show()
    }

    private fun loadSavedSettings() {
        val hour = sharedPreferences.getInt("alarm_hour", -1)
        val minute = sharedPreferences.getInt("alarm_minute", -1)

        if (hour != -1 && minute != -1) {
            binding.tvSelectedTime.text = String.format("%02d:%02d", hour, minute)
            binding.tvSelectedTime.tag = Pair(hour, minute)
        }

        // Load ignored holidays for current jurisdiction
        val savedCode = sharedPreferences.getString("jurisdiction_code", HolidayManager.DEFAULT_JURISDICTION_CODE) ?: HolidayManager.DEFAULT_JURISDICTION_CODE
        loadIgnoredHolidays(savedCode)
        
        updateUpcomingHolidayDisplay()
    }

    private fun loadIgnoredHolidays(jurisdictionCode: String) {
        val key = "ignored_holidays_$jurisdictionCode"
        val savedSet = sharedPreferences.getStringSet(key, emptySet())
        ignoredHolidays = java.util.HashSet(savedSet ?: emptySet())
    }

    private fun saveIgnoredHolidays(jurisdictionCode: String) {
        val key = "ignored_holidays_$jurisdictionCode"
        sharedPreferences.edit().putStringSet(key, ignoredHolidays).apply()
    }

    private fun updateUpcomingHolidayDisplay() {
        if (sharedPreferences.getBoolean("exclude_holidays", true)) {
             val code = sharedPreferences.getString("jurisdiction_code", HolidayManager.DEFAULT_JURISDICTION_CODE) ?: HolidayManager.DEFAULT_JURISDICTION_CODE
             val nextHoliday = holidayManager.getNextHoliday(code, ignoredHolidays)
             
             if (nextHoliday != null) {
                 binding.layoutUpcomingHoliday.visibility = View.VISIBLE
                 binding.tvUpcomingHolidayName.text = nextHoliday.name
                 
                 val dateFormat = SimpleDateFormat("MMM dd", Locale.getDefault())
                 binding.tvUpcomingHolidayDate.text = dateFormat.format(nextHoliday.date.time)
             } else {
                 binding.layoutUpcomingHoliday.visibility = View.GONE
             }
        } else {
            binding.layoutUpcomingHoliday.visibility = View.GONE
        }
        updateSpacerVisibility()
    }

    private fun updateAlarmCountdown() {
        val nextAlarm = alarmScheduler.getNextAlarmTime()
        val isEnabled = sharedPreferences.getBoolean("alarm_enabled", false)
        
        if (isEnabled && nextAlarm != null) {
             val diffInMillis = nextAlarm.timeInMillis - System.currentTimeMillis()
             if (diffInMillis > 0) {
                 val days = diffInMillis / (1000 * 60 * 60 * 24)
                 val hours = (diffInMillis / (1000 * 60 * 60)) % 24
                 val minutes = (diffInMillis / (1000 * 60)) % 60
                 
                 val timeStr = StringBuilder()
                 if (days > 0) timeStr.append("${days}d ")
                 if (hours > 0 || days > 0) timeStr.append("${hours}h ")
                 timeStr.append("${minutes}m")
                 
                 binding.tvNextAlarmLabel.text = "Next Alarm: "
                 binding.tvAlarmCountdown.text = timeStr.toString()
                 binding.tvAlarmCountdown.setTextColor(getColor(R.color.primary))
                 binding.layoutUpcomingAlarm.visibility = View.VISIBLE
                 binding.cardTime.alpha = 1.0f
             } else {
                 binding.layoutUpcomingAlarm.visibility = View.GONE
                 binding.cardTime.alpha = 1.0f
             }
        } else if (!isEnabled) {
            binding.tvNextAlarmLabel.text = ""
            binding.tvAlarmCountdown.text = "ALARM DISABLED"
            binding.tvAlarmCountdown.setTextColor(getColor(R.color.red))
            binding.layoutUpcomingAlarm.visibility = View.VISIBLE
            binding.cardTime.alpha = 0.6f
        } else {
            binding.layoutUpcomingAlarm.visibility = View.GONE
            binding.cardTime.alpha = 1.0f
        }
        updateSpacerVisibility()
    }
    
    private fun updateSpacerVisibility() {
        val alarmVisible = binding.layoutUpcomingAlarm.visibility == View.VISIBLE
        val holidayVisible = binding.layoutUpcomingHoliday.visibility == View.VISIBLE
        
        binding.spacerInfo.visibility = if (alarmVisible && holidayVisible) View.VISIBLE else View.GONE
    }



    override fun onBackPressed() {
        // Prevent accidental dismissal
        Toast.makeText(this, "Use Dismiss or Snooze buttons", Toast.LENGTH_SHORT).show()
    }
}
