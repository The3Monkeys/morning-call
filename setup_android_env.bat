@echo off
echo ======================================
echo 🔧 Android Environment Setup for BC Alarm
echo ======================================
echo.

REM Check if Android SDK exists
if not exist "%USERPROFILE%\AppData\Local\Android\Sdk" (
    echo ❌ Android SDK not found!
    echo.
    echo Please install Android Studio first:
    echo 1. Download from https://developer.android.com/studio
    echo 2. Run the installer
    echo 3. Complete the setup wizard
    echo.
    echo Then run this script again.
    pause
    exit /b 1
)

REM Set environment variables
set ANDROID_HOME=%USERPROFILE%\AppData\Local\Android\Sdk
set PATH=%PATH%;%ANDROID_HOME%\tools;%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\tools\bin

echo ✅ Android SDK found at: %ANDROID_HOME%
echo ✅ Environment variables configured!
echo.

REM Check for emulator
if exist "%ANDROID_HOME%\emulator\emulator.exe" (
    echo ✅ Android emulator found!
) else (
    echo ⚠️  Android emulator not found
    echo Please install emulator through Android Studio SDK Manager
)

REM Check for ADB
if exist "%ANDROID_HOME%\platform-tools\adb.exe" (
    echo ✅ ADB (Android Debug Bridge) found!
) else (
    echo ⚠️  ADB not found
    echo Please install platform tools through Android Studio SDK Manager
)

echo.
echo 🎯 You can now:
echo.
echo 📦 Build your BC Alarm app:
echo    gradlew assembleDebug
echo.
echo 📱 List available emulators:
echo    emulator -list-avds
echo.
echo 🚀 Start emulator (replace "YourDevice" with actual name):
echo    emulator -avd "YourDevice"
echo.
echo 🔍 View app logs:
echo    adb logcat ^| findstr MorningCall
echo.
echo 🧪 Run tests:
echo    test_emulator.sh
echo.
echo 📚 For help, see:
echo    android_studio_install_guide.md
echo    emulator_setup.md
echo.
pause