# PowerShell script to download Android Studio
# Run this script as Administrator

Write-Host "======================================" -ForegroundColor Green
Write-Host "📥 Android Studio Downloader" -ForegroundColor Green
Write-Host "======================================" -ForegroundColor Green
Write-Host ""

# Android Studio download URL (current stable version)
$downloadUrl = "https://dl.google.com/dl/android/studio/install/2023.1.1.28/android-studio-2023.1.1.28-windows.exe"
$outputPath = "$env:USERPROFILE\Downloads\android-studio-installer.exe"

Write-Host "Downloading Android Studio..." -ForegroundColor Yellow
Write-Host "From: $downloadUrl" -ForegroundColor Gray
Write-Host "To: $outputPath" -ForegroundColor Gray
Write-Host ""

try {
    # Create download progress indicator
    $webClient = New-Object System.Net.WebClient
    $webClient.Headers.Add("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")

    # Register event handler for download progress
    $webClient.add_DownloadProgressChanged({
        param($sender, $e)
        $progress = [int]($e.ProgressPercentage)
        $bytesReceived = $e.BytesReceived
        $totalBytes = $e.TotalBytesToReceive

        Write-Progress -Activity "Downloading Android Studio" -Status "$progress% Complete" -PercentComplete $progress
        Write-Host "`rDownloaded: $([math]::Round($bytesReceived/1MB, 2)) MB / $([math]::Round($totalBytes/1MB, 2)) MB" -NoNewline -ForegroundColor Cyan
    })

    # Register event handler for download completion
    $webClient.add_DownloadFileCompleted({
        param($sender, $e)
        if ($e.Error -eq $null) {
            Write-Host "`n✅ Download completed successfully!" -ForegroundColor Green
        } else {
            Write-Host "`n❌ Download failed: $($e.Error.Message)" -ForegroundColor Red
        }
    })

    # Start download
    Write-Host "Starting download..." -ForegroundColor Yellow
    $webClient.DownloadFileAsync($downloadUrl, $outputPath)

    # Wait for download to complete
    while ($webClient.IsBusy) {
        Start-Sleep -Milliseconds 100
    }

    # Verify download
    if (Test-Path $outputPath) {
        $fileSize = (Get-Item $outputPath).Length
        $fileSizeMB = [math]::Round($fileSize / 1MB, 2)
        Write-Host ""
        Write-Host "✅ File downloaded successfully!" -ForegroundColor Green
        Write-Host "📁 Location: $outputPath" -ForegroundColor Green
        Write-Host "📊 Size: $fileSizeMB MB" -ForegroundColor Green

        # Ask if user wants to start installation
        Write-Host ""
        $installNow = Read-Host "Do you want to start the installation now? (Y/N)"

        if ($installNow -eq "Y" -or $installNow -eq "y") {
            Write-Host "Starting Android Studio installer..." -ForegroundColor Yellow
            Start-Process $outputPath
            Write-Host "✅ Installer launched! Follow the installation wizard." -ForegroundColor Green
        } else {
            Write-Host "📦 Installer saved to: $outputPath" -ForegroundColor Yellow
            Write-Host "You can run it manually when ready!" -ForegroundColor Yellow
        }
    } else {
        Write-Host "❌ Download failed - file not found!" -ForegroundColor Red
    }

} catch {
    Write-Host "❌ Error during download: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "You can manually download from: https://developer.android.com/studio" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "======================================" -ForegroundColor Green
Write-Host "Next steps:" -ForegroundColor Green
Write-Host "1. Complete Android Studio installation" -ForegroundColor White
Write-Host "2. Run setup_android_env.bat" -ForegroundColor White
Write-Host "3. Create virtual device" -ForegroundColor White
Write-Host "4. Test your BC Alarm app!" -ForegroundColor White
Write-Host "======================================" -ForegroundColor Green
Write-Host ""
Write-Host "Press any key to exit..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")