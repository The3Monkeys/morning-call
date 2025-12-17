# Android Studio Installation Guide for BC Alarm

## 🚀 Quick Start

### Option 1: Automated Installer (Recommended)
1. Double-click `android_studio_installer.bat`
2. Follow the prompts
3. The script will guide you through everything!

### Option 2: Manual Installation
Follow the detailed steps below.

## 📥 Download Android Studio

### Step 1: Download
1. Visit: https://developer.android.com/studio
2. Click **"Download Android Studio"**
3. Accept the terms and conditions
4. Save the installer to your Downloads folder

### Step 2: Verify Download
- **File name**: `android-studio-*-windows.exe`
- **Size**: ~1-2 GB
- **Location**: `C:\Users\[YourName]\Downloads\`

## 📦 Installation Process

### Step 3: Run Installer
1. Navigate to your Downloads folder
2. Double-click `android-studio-*-windows.exe`
3. Click **"Yes"** when Windows asks for administrator permissions

### Step 4: Installation Options
**IMPORTANT**: Make sure these options are checked:
- ✅ **Android Studio**
- ✅ **Android SDK**
- ✅ **Android SDK Platform**
- ✅ **Android Virtual Device (AVD)**
- ✅ **Android Emulator**
- ✅ **Intel x86 Emulator Accelerator (HAXM installer)**

### Step 5: Choose Installation Location
- **Recommended**: Keep default locations
- **Android Studio**: `C:\Program Files\Android\Android Studio`
- **Android SDK**: `C:\Users\[YourName]\AppData\Local\Android\Sdk`

### Step 6: Complete Installation
1. Click **"Install"**
2. Wait for installation to complete (5-15 minutes)
3. Click **"Next"** then **"Finish"**

## ⚙️ Initial Setup

### Step 7: First Launch
1. Android Studio will open automatically
2. Choose **"Do not import settings"** (fresh install)
3. Click **"OK"**

### Step 8: Setup Wizard
1. Choose **"Standard"** installation type
2. Click **"Next"**
3. Select UI theme (Light/Dark - your preference)
4. Click **"Next"**
5. Verify components to download:
   - ✅ Android SDK
   - ✅ Android SDK Platform
   - ✅ Android Virtual Device
   - ✅ Performance (Intel HAXM)
6. Click **"Next"**
7. Accept licenses (click each license and select "Accept")
8. Click **"Finish"**

### Step 9: Download Components
- Wait for components to download (10-30 minutes depending on internet)
- This downloads Android SDK, emulator images, and build tools
- Click **"Finish"** when complete

## 📱 Create Your First Emulator

### Step 10: Create Virtual Device
1. Click **"Device Manager"** in Android Studio welcome screen
2. Click **"Create Device"**
3. Choose **"Phone"** category
4. Select **"Pixel 4"** (similar to Samsung S10E specs)
5. Click **"Next"**
6. Select **Android 12 (API 31)** system image
7. Click **"Download"** next to the image (if not already downloaded)
8. Wait for download to complete
9. Click **"Finish"**
10. Click **"Next"**
11. Name your device: **"BC Alarm Test Device"**
12. Click **"Finish"**

## 🔧 Environment Configuration

### Step 11: Set Up Environment Variables
Create a file called `setup_android_env.bat` with this content:
```batch
@echo off
echo Setting up Android environment for BC Alarm...
set ANDROID_HOME=%USERPROFILE%\AppData\Local\Android\Sdk
set PATH=%PATH%;%ANDROID_HOME%\tools;%ANDROID_HOME%\platform-tools
echo ✅ Android environment configured!
echo.
echo You can now:
echo - Build your app: gradlew assembleDebug
echo - Run emulator: emulator -avd "BC Alarm Test Device"
echo - View logs: adb logcat | grep MorningCall
echo.
pause
```

### Step 12: Run Environment Setup
1. Save the file above as `setup_android_env.bat`
2. Double-click to run it
3. This sets up your environment variables

## 🧪 Test Your BC Alarm App

### Step 13: Open Your Project
1. In Android Studio, click **"Open"**
2. Navigate to your BC Alarm project folder
3. Click **"OK"**
4. Wait for Gradle sync to complete

### Step 14: Run Your App
1. Click the **"Run"** button (green triangle) or press `Shift+F10`
2. Select **"BC Alarm Test Device"** from the device dropdown
3. Click **"OK"**
4. Wait for the emulator to boot (first time takes 2-5 minutes)
5. The app will automatically install and launch!

## 📋 Verification Checklist

### ✅ Installation Success Check:
- [ ] Android Studio opens without errors
- [ ] SDK Manager shows installed packages
- [ ] Device Manager shows your virtual device
- [ ] Emulator starts successfully
- [ ] BC Alarm app builds without errors
- [ ] App installs and runs on emulator

### ✅ Common Issues & Solutions:

**Issue: "HAXM installation failed"**
- **Solution**: Enable virtualization in BIOS (Intel VT-x or AMD-V)

**Issue: "Emulator won't start"**
- **Solution**: Try software rendering in emulator settings

**Issue: "SDK not found"**
- **Solution**: Run the environment setup script again

**Issue: "Build fails"**
- **Solution**: Update Gradle and sync project

## 🚀 Next Steps

Once Android Studio is installed:

1. **Test your BC Alarm app** using our test script:
   ```bash
   ./test_emulator.sh
   ```

2. **Create different virtual devices**:
   - Samsung Galaxy S10E profile
   - Different Android versions
   - Various screen sizes

3. **Test BC holiday functionality**:
   - Set alarms for holidays
   - Verify weekend exclusion
   - Check snooze functionality

## 📚 Additional Resources

- **Android Studio Documentation**: https://developer.android.com/studio/intro
- **Emulator Guide**: https://developer.android.com/studio/run/emulator
- **Troubleshooting**: https://developer.android.com/studio/troubleshoot

## 🆘 Need Help?

If you encounter issues:
1. Check the troubleshooting section above
2. Run the automated installer again: `android_studio_installer.bat`
3. The Android Studio setup wizard is very helpful!
4. Feel free to ask me for specific error help

---

**Ready to start?** Run the automated installer or follow the manual steps above. Your BC Alarm app will be running on an emulator in no time! 🎉