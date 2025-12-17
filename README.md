# Morning Call

**Morning Call** is an Android alarm clock application designed with a specific focus on **holiday-aware alarm scheduling**. It allows users to automatically skip alarms on public holidays, ensuring their sleep is uninterrupted on days off.

![Key Feature](https://img.shields.io/badge/Feature-Holiday%20Exclusion-blue) ![Platform](https://img.shields.io/badge/Platform-Android-green) ![Language](https://img.shields.io/badge/Language-Kotlin-purple)

## 📋 Key Features

- **Reliable Alarms**: Uses `AlarmManager` with `setExactAndAllowWhileIdle` to ensure alarms ring even in Doze mode.
- **Holiday Exclusion**: Automatically checks if the alarm date is a public holiday in the user's selected jurisdiction and skips the alarm if configured.
    - **Supported Jurisdictions**:
        - **Canada**: Federal and all Provinces/Territories (BC, ON, AB, QC, etc.)
        - **USA**: Federal and all 50 States (CA, TX, NY, FL, etc.) + DC.
- **Customizable Observation**: Users can view the holiday list and **uncheck specific holidays** they do not observe (e.g., if their workplace is open on Columbus Day).
- **Upcoming Holiday Display**: Shows the next upcoming holiday directly on the main screen so users know when their next day off is.
- **Robustness**:
    - **Boot Recovery**: Reschedules alarms automatically when the device reboots (`BootReceiver`).
    - **Samsung Optmiziation**: Includes logic (and documentation) to handle Samsung's aggressive battery optimization.

## 🏗️ Architecture & Code Structure

The project follows a standard Android MVVM-lite structure (mostly View-Controller in `MainActivity` for simplicity given the scope).

### Key Components

- **`MainActivity.kt`**: The central hub. Handles UI (TimePicker, Switch, Spinner, Dialogs), manages `SharedPreferences` for settings, and initiates alarm scheduling.
- **`HolidayManager.kt`**: The core logic engine.
    - Defines `Jurisdiction` and `HolidayResult` data classes.
    - Calculates holidays dynamically (e.g., "3rd Monday in February").
    - Supports holiday inheritance (e.g., BC inherits Federal Canada holidays).
    - Contains the logic for all 50 US States and Canadian Provinces.
- **`AlarmScheduler.kt`**: Helper class to interact with `AlarmManager`.
    - `scheduleDailyAlarm`: Sets the alarm.
    - `scheduleNextAlarm`: Called by receiver to set the *next* day's alarm (repeating logic).
    - `isValidAlarmDate`: Checks holiday/weekend exclusion rules.
- **`AlarmReceiver.kt`**: A `BroadcastReceiver` that triggers when the alarm fires.
    - Checks *again* if today is a holiday/weekend (double-check protection).
    - Launches `AlarmActivity` and `AlarmService`.
- **`AlarmService.kt`**: A Foreground Service responsible for playing the alarm ringtone and keeping the device awake.

## 🚀 Getting Started

### Prerequisites
- **Android Studio**: Iguana or later recommended.
- **JDK**: Java 17 (Gradle compatible).
- **SDK**: Compile SDK 34, Min SDK 26.

### Build Instructions

1.  **Clone the repository**:
    ```bash
    git clone https://github.com/yourusername/morningcall.git
    ```
2.  **Open in Android Studio**.
3.  **Sync Gradle**: Allow Android Studio to download dependencies.
4.  **Run**: Connect a device or start an emulator and click "Run".

### Command Line Build

To build the debug APK:
```bash
./gradlew assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

## 🛠️ Configuration

The app uses `SharedPreferences` named `MorningCallPrefs` to store:
- `alarm_hour`, `alarm_minute`: The scheduled time.
- `alarm_enabled`: Master switch.
- `exclude_weekends`, `exclude_holidays`: Boolean flags.
- `jurisdiction_code`: The selected region (e.g., "US_CA", "CA_BC").
- `ignored_holidays_<CODE>`: A Set<String> of holiday names the user has chosen to ignore.

## 🤝 Contributing

When adding new holidays:
1.  Open `HolidayManager.kt`.
2.  Locate `getRulesForJurisdiction`.
3.  Add case for the new jurisdiction or update existing rules.
4.  Use helpers like `fixed()`, `nthDay()`, `easterOffset()`, `lastMonday()` for easy definition.

---
*Built with ❤️ for better sleep.*
