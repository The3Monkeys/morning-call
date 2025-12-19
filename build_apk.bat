@echo off
REM Build script for Morning Call Alarm APK on Windows
REM This script requires Android SDK to be installed

echo Morning Call Alarm APK Builder
echo ====================

REM Check if Android SDK is available
if "%ANDROID_HOME%"=="" (
    echo ❌ ANDROID_HOME not set!
    echo Please install Android SDK and set ANDROID_HOME environment variable.
    echo.
    echo To install Android SDK:
    echo 1. Download Android Studio from https://developer.android.com/studio
    echo 2. Install Android SDK through Android Studio
    echo 3. Set ANDROID_HOME environment variable
    echo.
    echo For Samsung S10E, you'll need:
    echo - Android API Level 26+ (Android 8.0+)
    echo - Build Tools
    echo - Platform Tools
    pause
    exit /b 1
)

echo ✓ Android SDK found at: %ANDROID_HOME%

REM Build the APK
echo Building release APK...
call gradlew.bat assembleRelease

if %errorlevel% equ 0 (
    echo ✓ Build successful!
    echo APK location: app\build\outputs\apk\release\app-release-unsigned.apk
    echo.
    echo To install on your Samsung S10E:
    echo 1. Enable 'Developer Options' on your phone
    echo 2. Enable 'USB Debugging'
    echo 3. Connect phone via USB
    echo 4. Run: adb install app\build\outputs\apk\release\app-release-unsigned.apk
) else (
    echo ❌ Build failed!
    echo Check the error messages above.
)
pause