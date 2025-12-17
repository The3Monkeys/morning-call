@echo off
echo Building Samsung-optimized APK...
echo.

REM Clean previous build
echo Cleaning previous build...
call gradlew clean
if %errorlevel% neq 0 (
    echo ERROR: Clean failed
    pause
    exit /b 1
)

REM Build with Samsung-specific optimizations
echo.
echo Building Samsung-optimized APK...
call gradlew assembleDebug -Pandroid.injected.signing.store.file=none --stacktrace
if %errorlevel% neq 0 (
    echo ERROR: Build failed
    pause
    exit /b 1
)

REM Verify APK was created
if exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo.
    echo ✅ SUCCESS: Samsung-optimized APK built!
    echo.
    echo APK Location: app\build\outputs\apk\debug\app-debug.apk
    echo APK Size:
    for %%I in ("app\build\outputs\apk\debug\app-debug.apk") do echo %%~zI bytes
    echo.
    echo Next steps:
    echo 1. Connect your S10E via USB
    echo 2. Enable USB debugging (Settings ^> Developer options ^> USB debugging)
    echo 3. Run: adb install -r -t "app\build\outputs\apk\debug\app-debug.apk"
    echo.
) else (
    echo ERROR: APK file not found!
    pause
    exit /b 1
)

pause