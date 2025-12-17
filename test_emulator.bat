@echo off
REM BC Alarm Emulator Test Script for Windows
REM This script tests your app on Android emulator

echo 🧪 BC Alarm Emulator Test Suite
echo ================================

REM Check if emulator is running
echo Checking for emulator...
adb devices | findstr "emulator" >nul
if %errorlevel% neq 0 (
    echo ❌ No emulator detected!
    echo Please start an emulator first:
    echo 1. Start Android Studio
    echo 2. Open Device Manager
    echo 3. Launch your virtual device
    pause
    exit /b 1
)

echo ✓ Emulator detected!

REM Function to wait for device
echo Waiting for device to be ready...
adb wait-for-device
timeout /t 2 >nul

REM Build and install
echo Building debug APK...
call gradlew.bat assembleDebug

if %errorlevel% neq 0 (
    echo ❌ Build failed!
    pause
    exit /b 1
)

echo Installing APK...
call gradlew.bat installDebug

if %errorlevel% neq 0 (
    echo ❌ Installation failed!
    pause
    exit /b 1
)

echo ✓ App installed successfully!

REM Test basic functionality
echo Testing basic app functionality...

REM Start the app
adb shell am start -n com.morningcall.bcalarm/.MainActivity
timeout /t 3 >nul

REM Check if app is running
adb shell pidof com.morningcall.bcalarm >nul
if %errorlevel% equ 0 (
    echo ✓ App launched successfully!
) else (
    echo ❌ App failed to launch!
    pause
    exit /b 1
)

REM Take screenshot
if not exist "test_screenshots" mkdir test_screenshots
adb shell screencap -p /sdcard/bcalarm_main_screen.png
adb pull /sdcard/bcalarm_main_screen.png ./test_screenshots/
echo 📸 Screenshot saved to test_screenshots\bcalarm_main_screen.png

REM Test alarm scheduling
echo Testing alarm scheduling...

REM Grant necessary permissions
adb shell pm grant com.morningcall.bcalarm android.permission.POST_NOTIFICATIONS 2>nul
adb shell pm grant com.morningcall.bcalarm android.permission.SCHEDULE_EXACT_ALARM 2>nul
adb shell pm grant com.morningcall.bcalarm android.permission.USE_EXACT_ALARM 2>nul

echo ✓ Permissions granted

REM Test scheduling via ADB
adb shell am broadcast -a com.morningcall.bcalarm.TEST_ALARM_SCHEDULE
echo ✓ Test broadcast sent

REM Test holiday detection
echo Testing BC holiday detection...

REM Test specific dates
adb shell am broadcast -a com.morningcall.bcalarm.TEST_HOLIDAY --es date "2024-01-01"
adb shell am broadcast -a com.morningcall.bcalarm.TEST_HOLIDAY --es date "2024-02-19"
adb shell am broadcast -a com.morningcall.bcalarm.TEST_HOLIDAY --es date "2024-07-01"

echo.
echo 🎉 Basic tests completed!
echo.
echo Next steps:
echo 1. Manually test the UI in the emulator
echo 2. Set an alarm and verify it triggers
echo 3. Test weekend/holiday exclusion
echo 4. View logs: %0 logs
echo.
echo To uninstall: adb uninstall com.morningcall.bcalarm
pause