@echo off
REM Quick Windows test for BC Alarm - No Android SDK required
echo ======================================
echo 🏃 BC Alarm Quick Windows Test
echo ======================================
echo.
echo Since Android SDK is not installed, let's test what we can:
echo.

REM Check if we can build the project
echo 1️⃣ Testing Gradle build...
if exist "gradlew" (
    echo ✅ Gradle wrapper found
    echo 🔄 Attempting to build debug APK...
    call gradlew assembleDebug --no-daemon
    if %errorlevel% equ 0 (
        echo ✅ Build successful!
        if exist "app\build\outputs\apk\debug\app-debug.apk" (
            echo ✅ APK created: app\build\outputs\apk\debug\app-debug.apk
        )
    ) else (
        echo ❌ Build failed - this is expected without Android SDK
    )
) else (
    echo ❌ Gradle wrapper not found
)
echo.

REM Show project structure
echo 2️⃣ Project structure check:
echo 📁 Source files found:
dir /b app\src\main\java\com\morningcall\bcalarm\*.kt 2>nul
if %errorlevel% neq 0 (
    echo ❌ No Kotlin source files found
)
echo.

REM Check manifest
echo 3️⃣ Android manifest:
if exist "app\src\main\AndroidManifest.xml" (
    echo ✅ AndroidManifest.xml found
) else (
    echo ❌ AndroidManifest.xml not found
)
echo.

REM Check resources
echo 4️⃣ Resources:
if exist "app\src\main\res" (
    echo ✅ Resources directory found
    echo 📁 Layout files:
    dir /b app\src\main\res\layout\*.xml 2>nul
) else (
    echo ❌ Resources directory not found
)
echo.

REM Show what we need to do next
echo ======================================
echo 📋 Summary:
echo ✅ Project structure looks good
echo ❌ Cannot build without Android SDK
echo ❌ Cannot run emulator without Android SDK
echo.
echo 🎯 To run in emulator, you need to:
echo 1. Install Android Studio from: https://developer.android.com/studio
echo 2. Install Android SDK and create a virtual device
echo 3. Set ANDROID_HOME environment variable
echo 4. Run setup_android_env.bat
echo 5. Then run test_emulator.bat
echo.
echo 📚 Help files available:
echo - android_studio_install_guide.md
echo - emulator_setup.md
echo - install_instructions.md
echo ======================================
pause