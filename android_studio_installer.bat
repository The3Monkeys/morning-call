@echo off
REM Android Studio Download and Installation Script for Windows
REM This script will download and guide you through Android Studio installation

echo ======================================
echo BC Alarm - Android Studio Installer
echo ======================================
echo.
echo This script will help you download and install Android Studio
echo for testing your BC Alarm app on an emulator.
echo.

REM Check if Android Studio is already installed
if exist "%ProgramFiles%\Android\Android Studio" (
    echo ✅ Android Studio appears to be already installed!
    echo Location: %ProgramFiles%\Android\Android Studio
    echo.
    echo You can skip to the setup section or reinstall if needed.
    echo.
    choice /C SR /M "Do you want to (S)kip to setup or (R)einstall?"
    if errorlevel 2 goto :download
    if errorlevel 1 goto :setup
)

:download
echo 📥 Downloading Android Studio...
echo.
echo Opening download page in your browser...
echo Please download the installer from the official website.
echo.
echo 🔗 Download URL: https://developer.android.com/studio
echo.

REM Open the download page
start https://developer.android.com/studio
echo.
echo ⏳ Please download the installer and then return here to continue...
echo Press any key when you've downloaded the installer...
pause > nul

:install
echo.
echo 📦 Starting Android Studio installation...
echo.
echo ⚠️  IMPORTANT: During installation, make sure to check:
echo    ✓ Android SDK
echo    ✓ Android SDK Platform
echo    ✓ Android Virtual Device (AVD)
echo    ✓ Android Emulator
echo    ✓ Intel x86 Emulator Accelerator (HAXM installer)
echo.
echo Press any key when you're ready to start the installation...
pause > nul

echo.
echo 🔍 Looking for Android Studio installer...

REM Common download locations
set "download_paths=%USERPROFILE%\Downloads\android-studio-*-windows.exe"
set "download_paths=%download_paths% %USERPROFILE%\Desktop\android-studio-*-windows.exe"

for %%p in (%download_paths%) do (
    if exist "%%p" (
        echo ✅ Found installer: %%p
        echo.
        echo Starting installation...
        start "" "%%p"
        goto :wait_install
    )
)

echo ❌ Could not find Android Studio installer.
echo.
echo Please manually run the installer you downloaded.
echo It should be in your Downloads folder: %USERPROFILE%\Downloads\
echo.
echo Press any key when installation is complete...
pause > nul
goto :setup

:wait_install
echo.
echo ⏳ Waiting for installation to complete...
echo Please complete the Android Studio installation.
echo.
echo When installation is finished, press any key to continue...
pause > nul

:setup
echo.
echo 🔧 Setting up Android Studio for BC Alarm...
echo.

REM Create environment setup script
echo Creating environment setup script...
echo @echo off > setup_android_env.bat
echo REM Android Environment Setup for BC Alarm >> setup_android_env.bat
echo. >> setup_android_env.bat
echo set ANDROID_HOME=%USERPROFILE%\AppData\Local\Android\Sdk >> setup_android_env.bat
echo set PATH=%%PATH%%;%%ANDROID_HOME%%\tools;%%ANDROID_HOME%%\platform-tools >> setup_android_env.bat
echo. >> setup_android_env.bat
echo echo ✅ Android environment configured! >> setup_android_env.bat
echo echo. >> setup_android_env.bat
echo echo You can now build your BC Alarm app! >> setup_android_env.bat
echo echo Run: gradlew assembleDebug >> setup_android_env.bat
echo pause >> setup_android_env.bat

echo ✅ Environment setup script created: setup_android_env.bat
echo.

:next_steps
echo ======================================
echo 🎉 Android Studio Installation Complete!
echo ======================================
echo.
echo Next steps:
echo.
echo 1️⃣ Launch Android Studio
echo    Start Menu ^> Android Studio
echo.
echo 2️⃣ Complete Setup Wizard
echo    - Choose Standard installation
echo    - Accept licenses
echo    - Let it download components
echo.
echo 3️⃣ Create Virtual Device
echo    - Click Device Manager
echo    - Create Device
echo    - Choose Pixel 4 (similar to Samsung S10E)
echo    - Download Android 12 (API 31)
echo    - Name it "BC Alarm Test"
echo.
echo 4️⃣ Run Environment Setup
echo    Double-click: setup_android_env.bat
echo.
echo 5️⃣ Test Your App
echo    - Open your BC Alarm project
echo    - Click Run button
echo    - Select your virtual device
echo    - Wait for app to install and launch
echo.
echo 📚 For detailed instructions, see:
echo    emulator_setup.md
echo    test_emulator.sh
echo.
echo 🆘 Need help? The Android Studio setup wizard will guide you!
echo.
echo Press any key to exit...
pause > nul