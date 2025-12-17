# BC Alarm - Android Emulator Testing Guide

## Quick Start Options

Since we don't have Android emulator tools in this environment, here are your best options:

## Option 1: Android Studio (Recommended)

### Install Android Studio
1. Download from https://developer.android.com/studio
2. Install with Android SDK and Emulator
3. Launch Android Studio

### Create Virtual Device
1. Open **Device Manager** in Android Studio
2. Click **Create Device**
3. Choose **Phone** category
4. Select **Pixel 4** (similar specs to Samsung S10E)
5. Download **Android 12 (API 31)** system image
6. Name it "BC Alarm Test Device"

### Run Your App
1. Open your BC Alarm project in Android Studio
2. Click **Run** button (green triangle)
3. Select your virtual device
4. Wait for emulator to boot and app to install

## Option 2: Command Line Setup

### Install SDK Tools Only
```bash
# Download command line tools
wget https://dl.google.com/android/repository/commandlinetools-win-9477386_latest.zip

# Extract and set up
unzip commandlinetools-win-9477386_latest.zip
mkdir -p android-sdk/cmdline-tools
mv cmdline-tools android-sdk/cmdline-tools/latest

# Set environment
export ANDROID_HOME="$PWD/android-sdk"
export PATH="$PATH:$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools"
```

### Create AVD via Command Line
```bash
# List available system images
sdkmanager --list | grep "system-images"

# Download Android 12 system image
sdkmanager "system-images;android-31;google_apis;x86_64"

# Create AVD
avdmanager create avd -n "BCAlarmEmulator" -k "system-images;android-31;google_apis;x86_64" -d "pixel_4"

# Start emulator
emulator -avd BCAlarmEmulator
```

## Option 3: Cloud-Based Emulators

### Firebase Test Lab
- Upload APK to Firebase Console
- Test on real devices remotely
- Free tier available

### AWS Device Farm
- Access real Samsung devices
- Pay-per-use model
- Good for comprehensive testing

### BrowserStack
- Cloud-based device testing
- Instant access to Samsung S10E
- Free trial available

## Option 4: Samsung Remote Test Lab

### Samsung's Official Testing
1. Visit https://developer.samsung.com/remote-test-lab
2. Create Samsung Developer account
3. Book a Samsung S10E device slot
4. Upload and test your APK remotely
5. Free access to real Samsung devices

## Emulator Configuration for BC Alarm

### Recommended Settings
- **Device**: Pixel 4 (similar to Samsung S10E)
- **Android Version**: 12 (API 31)
- **RAM**: 4GB
- **Storage**: 16GB
- **CPU**: x86_64

### Required Features
- ✅ Google APIs
- ✅ Play Store
- ✅ Hardware acceleration (HAXM on Intel, Hyper-V on AMD)

## Testing Checklist

### Basic Functionality
- [ ] App launches without crashes
- [ ] Time picker works correctly
- [ ] Settings are saved
- [ ] Alarm can be enabled/disabled

### Alarm Features
- [ ] Alarm triggers at set time
- [ ] BC holidays are correctly detected
- [ ] Weekend exclusion works
- [ ] Snooze functionality
- [ ] Alarm sound plays
- [ ] Vibration works

### System Integration
- [ ] Boot receiver reschedules alarms
- [ ] Permissions are requested properly
- [ ] App survives configuration changes
- [ ] Background execution works

## Troubleshooting

### Emulator Issues
```bash
# Check emulator version
emulator -version

# List AVDs
emulator -list-avds

# Start with verbose logging
emulator -avd BCAlarmEmulator -verbose

# Wipe data if corrupted
emulator -avd BCAlarmEmulator -wipe-data
```

### Performance Issues
- Enable hardware acceleration
- Increase emulator RAM
- Use x86_64 system image
- Close unnecessary applications

### Build Issues
```bash
# Clean build
./gradlew clean

# Rebuild
./gradlew assembleDebug

# Install to running emulator
./gradlew installDebug
```

## Quick Commands Reference

```bash
# Build debug APK
./gradlew assembleDebug

# Install to connected emulator/device
./gradlew installDebug

# Run tests
./gradlew test

# View connected devices
adb devices

# View logs
adb logcat | grep MorningCall

# Uninstall app
adb uninstall com.morningcall.bcalarm
```

## Next Steps

1. **Choose your preferred method** (Android Studio recommended)
2. **Set up emulator** with recommended settings
3. **Build and install** your BC Alarm app
4. **Test all features** using the checklist above
5. **Test on real Samsung S10E** when ready

The emulator will let you test the BC holiday detection, alarm scheduling, and all features without needing the physical device!