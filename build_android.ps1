$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (Test-Path .\gradlew.bat) { & .\gradlew.bat :app:assembleDebug }
elseif (Get-Command gradle -ErrorAction SilentlyContinue) { & gradle :app:assembleDebug }
else { throw '未找到 Gradle。使用 Android Studio 同步本项目，或安装 Gradle 8.13。' }
if ($LASTEXITCODE -ne 0) { throw 'Build failed' }
Write-Host 'APK: app/build/outputs/apk/debug/app-debug.apk'
