#!/bin/bash

# BC Alarm Emulator Test Script
# This script tests your app on Android emulator

echo "🧪 BC Alarm Emulator Test Suite"
echo "================================"

# Check if emulator is running
if ! adb devices | grep -q "emulator"; then
    echo "❌ No emulator detected!"
    echo "Please start an emulator first:"
    echo "1. Start Android Studio"
    echo "2. Open Device Manager"
    echo "3. Launch your virtual device"
    exit 1
fi

echo "✓ Emulator detected!"

# Function to wait for device
wait_for_device() {
    echo "Waiting for device to be ready..."
    adb wait-for-device
    sleep 2
}

# Function to build and install
build_and_install() {
    echo "Building debug APK..."
    ./gradlew assembleDebug

    if [ $? -ne 0 ]; then
        echo "❌ Build failed!"
        exit 1
    fi

    echo "Installing APK..."
    ./gradlew installDebug

    if [ $? -ne 0 ]; then
        echo "❌ Installation failed!"
        exit 1
    fi

    echo "✓ App installed successfully!"
}

# Function to test basic functionality
test_basic_functionality() {
    echo "Testing basic app functionality..."

    # Start the app
    adb shell am start -n com.morningcall.bcalarm/.MainActivity
    sleep 3

    # Check if app is running
    if adb shell pidof com.morningcall.bcalarm > /dev/null; then
        echo "✓ App launched successfully!"
    else
        echo "❌ App failed to launch!"
        return 1
    fi

    # Take screenshot
    adb shell screencap -p /sdcard/bcalarm_main_screen.png
    adb pull /sdcard/bcalarm_main_screen.png ./test_screenshots/
    echo "📸 Screenshot saved to test_screenshots/bcalarm_main_screen.png"
}

# Function to test alarm scheduling
test_alarm_scheduling() {
    echo "Testing alarm scheduling..."

    # Grant necessary permissions
    adb shell pm grant com.morningcall.bcalarm android.permission.POST_NOTIFICATIONS
    adb shell pm grant com.morningcall.bcalarm android.permission.SCHEDULE_EXACT_ALARM
    adb shell pm grant com.morningcall.bcalarm android.permission.USE_EXACT_ALARM

    echo "✓ Permissions granted"

    # Test scheduling via ADB (simulating user interaction)
    # This would normally require UI automation, but we can test the receiver
    adb shell am broadcast -a com.morningcall.bcalarm.TEST_ALARM_SCHEDULE
    echo "✓ Test broadcast sent"
}

# Function to test holiday detection
test_holiday_detection() {
    echo "Testing BC holiday detection..."

    # Test specific dates
    holidays=(
        "2024-01-01:New Year's Day"
        "2024-02-19:Family Day"
        "2024-03-29:Good Friday"
        "2024-07-01:Canada Day"
        "2024-12-25:Christmas Day"
    )

    for holiday in "${holidays[@]}"; do
        IFS=':' read -r date name <<< "$holiday"
        echo "Testing $name ($date)..."

        # Set device date (requires root or special permissions)
        # adb shell date -s "$date 12:00:00"

        # Test via broadcast instead
        adb shell am broadcast -a com.morningcall.bcalarm.TEST_HOLIDAY --es date "$date"
    done
}

# Function to view logs
view_logs() {
    echo "Viewing app logs..."
    echo "Press Ctrl+C to stop viewing logs"
    adb logcat | grep -E "MorningCall|BCAlarm|Alarm"
}

# Function to cleanup
cleanup() {
    echo "Cleaning up..."
    adb shell rm -f /sdcard/bcalarm_*.png
    echo "✓ Cleanup complete"
}

# Main test flow
main() {
    mkdir -p test_screenshots

    wait_for_device
    build_and_install
    test_basic_functionality
    test_alarm_scheduling
    test_holiday_detection

    echo ""
    echo "🎉 Basic tests completed!"
    echo ""
    echo "Next steps:"
    echo "1. Manually test the UI in the emulator"
    echo "2. Set an alarm and verify it triggers"
    echo "3. Test weekend/holiday exclusion"
    echo "4. View logs: $0 logs"
    echo ""
    echo "To uninstall: adb uninstall com.morningcall.bcalarm"
}

# Command line options
case "$1" in
    "logs")
        view_logs
        ;;
    "cleanup")
        cleanup
        ;;
    "test")
        main
        ;;
    *)
        echo "Usage: $0 [test|logs|cleanup]"
        echo ""
        echo "Commands:"
        echo "  test     - Run full test suite (default)"
        echo "  logs     - View app logs"
        echo "  cleanup  - Clean up test files"
        echo ""
        echo "Run 'test' to start testing your BC Alarm app!"
        main
        ;;
esac