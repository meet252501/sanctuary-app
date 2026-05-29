param(
    [string]$ScreenshotName = "screenshot_$(Get-Date -Format 'yyyyMMdd_HHmmss').png"
)

$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"

if (-not (Test-Path $adb)) {
    Write-Host "❌ ADB not found at $adb. Ensure Android Studio is installed." -ForegroundColor Red
    exit 1
}

$devices = & $adb devices | Select-String -Pattern "\bdevice\b"
if (-not $devices) {
    Write-Host "📱 No Android device or emulator found." -ForegroundColor Yellow
    Write-Host "Please start your emulator in Android Studio or connect your phone via USB debugging." -ForegroundColor Cyan
    exit 1
}

Write-Host "📸 Taking screenshot..." -ForegroundColor Cyan
& $adb shell screencap -p /sdcard/$ScreenshotName
& $adb pull /sdcard/$ScreenshotName .
& $adb shell rm /sdcard/$ScreenshotName

if (Test-Path $ScreenshotName) {
    Write-Host "✅ Screenshot saved to: $(Get-Location)\$ScreenshotName" -ForegroundColor Green
    
    # Try to open it
    Invoke-Item $ScreenshotName
} else {
    Write-Host "❌ Failed to take screenshot." -ForegroundColor Red
}
