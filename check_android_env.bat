@echo off
REM Check Android Environment Status for BC Alarm Project
echo ======================================
echo 🔍 Android Environment Status Check
echo ======================================
echo.

REM Check ANDROID_HOME
echo Checking ANDROID_HOME...
if "%ANDROID_HOME%"=="" (
    echo ❌ ANDROID_HOME is not set
    echo Please run setup_android_env.bat first
) else (
    echo ✅ ANDROID_HOME: %ANDROID_HOME%
)
echo.

REM Check for Android SDK
echo Checking Android SDK...
if exist "%USERPROFILE%\AppData\Local\Android\Sdk" (
    echo ✅ Android SDK found at: %USERPROFILE%\AppData\Local\Android\Sdk
) else (
    echo ❌ Android SDK not found at default location
    echo Please install Android Studio first
)
echo.

REM Check for ADB
echo Checking ADB (Android Debug Bridge)...
where adb >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ ADB is available in PATH
    adb version
) else (
    echo ❌ ADB not found in PATH
    echo Please ensure Android SDK Platform Tools are installed
)
echo.

REM Check for emulator
echo Checking Android Emulator...
where emulator >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Android emulator is available
) else (
    echo ❌ Android emulator not found
    echo Please install emulator through Android Studio
)
echo.

REM Check for Gradle
echo Checking Gradle...
if exist "gradlew.bat" (
    echo ✅ Gradle wrapper found: gradlew.bat
) else (
    echo ❌ Gradle wrapper not found
    echo Please ensure gradlew.bat exists in project root
)
echo.

REM List available AVDs (Android Virtual Devices)
echo Checking for available virtual devices...
where emulator >nul 2>&1
if %errorlevel% equ 0 (
    echo Available Android Virtual Devices:
    emulator -list-avds 2>nul
    if %errorlevel% neq 0 (
        echo No virtual devices found. Please create one in Android Studio.
    )
) else (
    echo Cannot check for virtual devices - emulator not found
)
echo.

REM Check connected devices
echo Checking connected devices...
where adb >nul 2>&1
if %errorlevel% equ 0 (
    echo Connected devices:
    adb devices
) else (
    echo Cannot check devices - ADB not found
)
echo.

REM Check Java
echo Checking Java...
where java >nul 2>&1
if %errorlevel% equ 0 (
    echo ✅ Java is available
    java -version
) else (
    echo ❌ Java not found
    echo Please install Java JDK 8 or higher
)
echo.

echo ======================================
echo Summary:
echo - Run 'setup_android_env.bat' to configure environment
echo - Install Android Studio if not already installed
echo - Create a virtual device in Android Studio
echo - Use 'test_emulator.bat' to test your app
echo ======================================
pause