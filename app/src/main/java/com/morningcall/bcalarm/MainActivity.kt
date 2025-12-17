package com.morningcall.bcalarm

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
import com.morningcall.bcalarm.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var alarmScheduler: AlarmScheduler
    private lateinit var tonePicker: AlarmTonePicker
    private var selectedToneUri: Uri? = null
    private lateinit var holidayManager: HolidayManager
    private lateinit var jurisdictionCodes: List<String>
    private lateinit var ignoredHolidays: MutableSet<String>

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

        binding.btnShowHolidays.setOnClickListener {
            showHolidaysDialog()
        }

        setupJurisdictionSpinner()
        setupUI()
        checkExactAlarmPermission()
        loadSavedSettings()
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
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        
        val selectedPosition = binding.spinnerJurisdiction.selectedItemPosition
        val jurisdictionCode = if (selectedPosition >= 0 && selectedPosition < jurisdictionCodes.size) {
            jurisdictionCodes[selectedPosition]
        } else {
            "CA_BC"
        }
        
        // Get ALL holidays for the jurisdiction
        val holidays = holidayManager.getHolidays(currentYear, jurisdictionCode)
        val jurisdictionName = holidayManager.getJurisdictionByCode(jurisdictionCode)?.name ?: jurisdictionCode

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

    private fun setupUI() {
        binding.apply {
            // Main alarm time picker
            timePicker.setOnClickListener {
                showTimePicker()
            }

            // Toggle for the entire alarm
            switchAlarm.setOnCheckedChangeListener { _, isChecked ->
                // Save state immediately
                sharedPreferences.edit().putBoolean("alarm_enabled", isChecked).apply()

                if (isChecked) {
                    scheduleAlarm()
                } else {
                    cancelAlarm()
                }
            }

            // Settings button to toggle visibility of the settings container
            btnSettings.setOnClickListener {
                if (settingsContainer.visibility == View.VISIBLE) {
                    settingsContainer.visibility = View.GONE
                } else {
                    settingsContainer.visibility = View.VISIBLE
                }
            }

            // Save button within the settings container
            btnSave.setOnClickListener {
                saveSettings()
                if (binding.switchAlarm.isChecked) {
                    scheduleAlarm()
                }
                Toast.makeText(this@MainActivity, "Settings saved!", Toast.LENGTH_SHORT).show()
            }

            // Tone selection button within the settings container
            btnSelectTone.setOnClickListener {
                Log.d("MainActivity", "Tone picker button clicked")
                showTonePicker()
            }
            
            checkboxHolidays.setOnCheckedChangeListener { _, _ ->
                updateUpcomingHolidayDisplay()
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
            Toast.makeText(this, "Alarm scheduled for $hour:$minute", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Please select a time", Toast.LENGTH_SHORT).show()
        }
    }

    private fun cancelAlarm() {
        alarmScheduler.cancelAlarm()
        Toast.makeText(this, "Alarm cancelled", Toast.LENGTH_SHORT).show()
    }

    private fun saveSettings() {
        val editor = sharedPreferences.edit()
        val timePair = binding.tvSelectedTime.tag as? Pair<*, *> 

        if (timePair != null) {
            editor.putInt("alarm_hour", timePair.first as Int)
            editor.putInt("alarm_minute", timePair.second as Int)
        }

        editor.putBoolean("alarm_enabled", binding.switchAlarm.isChecked)
        editor.putBoolean("exclude_weekends", binding.checkboxWeekends.isChecked)
        editor.putBoolean("exclude_holidays", binding.checkboxHolidays.isChecked)

        // Save alarm tone
        editor.putString("alarm_tone_uri", selectedToneUri?.toString())
        
        // Save jurisdiction
        val selectedPosition = binding.spinnerJurisdiction.selectedItemPosition
        if (selectedPosition >= 0 && selectedPosition < jurisdictionCodes.size) {
            editor.putString("jurisdiction_code", jurisdictionCodes[selectedPosition])
        }
        
        editor.apply()
    }

    private fun setupJurisdictionSpinner() {
        val jurisdictions = holidayManager.getJurisdictions()
        val names = jurisdictions.map { it.name }
        jurisdictionCodes = jurisdictions.map { it.code }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, names)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerJurisdiction.adapter = adapter
        
        binding.spinnerJurisdiction.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                // When jurisdiction changes, load its ignored set
                val code = jurisdictionCodes[position]
                loadIgnoredHolidays(code)
                updateUpcomingHolidayDisplay()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Do nothing
            }
        }
    }

    private fun showTonePicker() {
        tonePicker.showTonePicker(selectedToneUri) { uri ->
            selectedToneUri = uri
            updateToneDisplay()
            saveSettings() // Save settings immediately after picking a tone
            Toast.makeText(this, "Alarm tone updated!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadSavedSettings() {
        val hour = sharedPreferences.getInt("alarm_hour", -1)
        val minute = sharedPreferences.getInt("alarm_minute", -1)

        if (hour != -1 && minute != -1) {
            binding.tvSelectedTime.text = String.format("%02d:%02d", hour, minute)
            binding.tvSelectedTime.tag = Pair(hour, minute)
        }

        binding.switchAlarm.isChecked = sharedPreferences.getBoolean("alarm_enabled", false)
        binding.checkboxWeekends.isChecked = sharedPreferences.getBoolean("exclude_weekends", true)
        binding.checkboxHolidays.isChecked = sharedPreferences.getBoolean("exclude_holidays", true)

        // Load saved alarm tone
        val toneUriString = sharedPreferences.getString("alarm_tone_uri", null)
        selectedToneUri = if (toneUriString != null) Uri.parse(toneUriString) else null
        updateToneDisplay()
        
        // Load jurisdiction
        val savedCode = sharedPreferences.getString("jurisdiction_code", "CA_BC") ?: "CA_BC"
        val index = jurisdictionCodes.indexOf(savedCode)
        if (index >= 0) {
            binding.spinnerJurisdiction.setSelection(index)
            // Load ignored holidays for this saved jurisdiction
            loadIgnoredHolidays(savedCode)
        } else {
             loadIgnoredHolidays("CA_BC") // Default
        }
        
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
        if (binding.checkboxHolidays.isChecked) {
             val selectedPosition = binding.spinnerJurisdiction.selectedItemPosition
             if (selectedPosition >= 0 && selectedPosition < jurisdictionCodes.size) {
                 val code = jurisdictionCodes[selectedPosition]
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
        } else {
            binding.layoutUpcomingHoliday.visibility = View.GONE
        }
    }

    private fun updateToneDisplay() {
        val toneName = AlarmTonePicker.getToneName(this, selectedToneUri)
        binding.tvSelectedTone.text = "Tone: $toneName"

        // Debug: Ensure tone picker is visible
        Log.d("MainActivity", "Updating tone display: $toneName")
        binding.cardTone.visibility = View.VISIBLE
        binding.tvSelectedTone.visibility = View.VISIBLE
        binding.btnSelectTone.visibility = View.VISIBLE
    }

    override fun onBackPressed() {
        // Prevent accidental dismissal
        Toast.makeText(this, "Use Dismiss or Snooze buttons", Toast.LENGTH_SHORT).show()
    }
}
