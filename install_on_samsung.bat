@echo off
echo ==========================================
echo Samsung Galaxy S10E - Morning Call BC Alarm Installer
echo ==========================================
echo.

REM Check if APK exists
if not exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo ❌ APK not found! Building now...
    echo.
    call gradlew assembleDebug
    if %errorlevel% neq 0 (
        echo ❌ Build failed!
        pause
        exit /b 1
    )
)

echo ✅ APK found!
echo.

REM Check for ADB
where adb >nul 2>nul
if %errorlevel% neq 0 (
    echo ⚠️  ADB not found in PATH
    echo.
    echo Alternative installation methods:
    echo.
    echo METHOD 1 - USB Transfer (Easiest):
    echo 1. Connect your S10E via USB
    echo 2. Copy this file to your phone: app\build\outputs\apk\debug\app-debug.apk
    echo 3. On phone: My Files ^> Downloads ^> tap app-debug.apk
    echo.
    echo METHOD 2 - Install ADB:
    echo 1. Download: https://developer.android.com/studio/releases/platform-tools
    echo 2. Extract and add to PATH
    echo 3. Enable USB debugging on phone
    echo 4. Run this script again
    echo.
    pause
    exit /b 1
)

echo ✅ ADB found!
echo.
echo Step 1: Checking device connection...
adb devices

echo.
echo Step 2: Installing Samsung-optimized alarm app...
echo This may take 10-30 seconds... please wait...
echo.

REM Try installation with Samsung-specific flags
adb install -r -t -d -g "app\build\outputs\apk\debug\app-debug.apk"

if %errorlevel% equ 0 (
    echo.
    echo 🎉 SUCCESS! Alarm app installed successfully!
    echo.
    echo 📱 NEXT STEPS ON YOUR S10E:
    echo ===================================
    echo 1. 🔋 Settings > Battery > Battery Optimization
    echo    Find "Morning Call BC" > Select "Don't optimize"
    echo.
    echo 2. 🔊 Settings > Sounds and Vibration > Do Not Disturb
    echo    Allow exceptions > Alarms > ON
    echo    App exceptions > Add Morning Call BC
    echo.
    echo 3. 🔓 Settings > Apps > Morning Call BC > Permissions
    echo    Allow ALL permissions (especially audio/modify settings)
    echo.
    echo 4. 🔔 Settings > Sounds and Vibration > Alarm tone
    echo    Set a default alarm tone (not "None")
    echo.
    echo 5. 📢 Test: Set alarm for 1 minute, lock phone, wait!
    echo.
) else (
    echo.
    echo ❌ ADB installation failed!
    echo.
    echo Trying USB transfer method...
    echo.
    echo Please manually copy the APK:
    echo From: app\build\outputs\apk\debug\app-debug.apk
    echo To: Your S10E Download folder
    echo Then: My Files ^> Downloads ^> tap app-debug.apk
    echo.
)

echo.
echo For detailed troubleshooting, see: samsung_install_fix.md
echo.
pause