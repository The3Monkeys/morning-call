# BC Alarm - Samsung S10E Installation Guide

## Prerequisites

Your Samsung S10E needs:
- Android 8.0+ (API Level 26+)
- USB Debugging enabled
- Developer Options unlocked

## Installation Methods

### Method 1: Build Locally (Recommended)

1. **Install Android Studio**
   - Download from https://developer.android.com/studio
   - Install with Android SDK

2. **Set Environment Variables**
   ```bash
   # Add to your .bashrc or .zshrc
   export ANDROID_HOME="$HOME/AppData/Local/Android/Sdk"
   export PATH="$PATH:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools"
   ```

3. **Build the APK**
   ```bash
   ./build_apk.sh
   ```

4. **Install via ADB**
   ```bash
   adb install app/build/outputs/apk/release/app-release-unsigned.apk
   ```

### Method 2: Direct APK Transfer

1. **Build on another computer** with Android SDK
2. **Transfer APK** to your phone via:
   - USB cable
   - Email
   - Cloud storage (Google Drive, Dropbox)
3. **Install manually** by opening the APK file

### Method 3: Use Android Studio

1. **Open project** in Android Studio
2. **Connect your S10E** via USB
3. **Click Run** button
4. **Select your device** from the deployment target

## Phone Setup

### Enable Developer Options
1. Go to **Settings > About phone > Software information**
2. Tap **Build number** 7 times
3. Go back to **Settings > Developer options**

### Enable USB Debugging
1. In **Developer options**
2. Turn on **USB debugging**
3. Confirm the security prompt

## App Permissions

The app requires these permissions:
- **Alarm permissions** (Android 12+)
- **Boot completion** (to reschedule after restart)
- **Vibration** (for alarm alerts)
- **Audio** (for alarm sounds)

## Troubleshooting

### Build Issues
- Ensure Android SDK is properly installed
- Check that `ANDROID_HOME` is set correctly
- Update Gradle if needed: `./gradlew --refresh-dependencies`

### Installation Issues
- Enable "Install from unknown sources" in Settings
- Check that USB debugging is enabled
- Try different USB cable/port

### Runtime Issues
- Grant all requested permissions when prompted
- Check battery optimization settings
- Ensure the app is not restricted by Samsung's battery management

## Features

✅ Smart alarm scheduling
✅ BC holiday detection
✅ Weekend exclusion
✅ Snooze functionality
✅ Persistent settings
✅ Boot-time rescheduling

## Build Configuration

- **Min SDK**: 26 (Android 8.0)
- **Target SDK**: 34 (Android 14)
- **Architecture**: Universal (arm64-v8a, armeabi-v7a, x86, x86_64)