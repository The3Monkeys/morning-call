@echo off
echo ==========================================
echo Samsung S10E Installation Diagnostic Tool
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

echo ✅ APK found: app-debug.apk
echo.

REM APK Analysis
echo 📊 APK Analysis:
echo ==========================================
for %%I in ("app\build\outputs\apk\debug\app-debug.apk") do (
    echo Size: %%~zI bytes (%%~zI/1024/1024 MB)
)
echo.

REM Check for ADB
echo 🔍 Checking ADB availability...
where adb >nul 2>nul
if %errorlevel% equ 0 (
    echo ✅ ADB found!
    echo.

    echo 📱 Connected devices:
    adb devices
    echo.

    REM Try emergency installation
    echo 🚀 Attempting emergency installation...
    echo.
    adb install -r -t -d -g --force-queryable "app\build\outputs\apk\debug\app-debug.apk"

    if %errorlevel% equ 0 (
        echo.
        echo 🎉 SUCCESS! App installed via ADB!
        echo.
        echo Next steps:
        echo 1. Check your app drawer for "Morning Call BC"
        echo 2. Version should show "v1.1" in subtitle
        echo 3. Look for "Alarm Tone" section in settings
        echo.
    ) else (
        echo.
        echo ❌ ADB installation failed.
        echo.
        echo Trying alternative methods...
        echo.
        goto MANUAL_METHODS
    )
) else (
    echo ⚠️  ADB not found
    echo.
    :MANUAL_METHODS
    echo 📋 Manual Installation Methods:
    echo ==========================================
    echo.
    echo Method 1 - Force Complete (30 seconds):
    echo 1. Install APK normally on phone
    echo 2. When it hangs, press HOME button
    echo 3. Wait 30-60 seconds
    echo 4. Check Settings ^> Apps ^> search "Morning Call"
    echo.
    echo Method 2 - Samsung My Files:
    echo 1. Copy APK to phone storage via USB
    echo 2. Use "My Files" app (not Google Drive)
    echo 3. Navigate to Download folder
    echo 4. Tap APK to install
    echo.
    echo Method 3 - Samsung Smart Switch:
    echo 1. Download Samsung Smart Switch on PC
    echo 2. Connect phone via USB
    echo 3. Use Smart Switch to install APK
    echo.
)

echo.
echo For detailed troubleshooting, see: samsung_installation_emergency.md
echo.
pause