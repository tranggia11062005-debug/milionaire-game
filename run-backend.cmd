@echo off
setlocal
cd /d "%~dp0millionaire-game_backend" || exit /b 1

powershell.exe -NoProfile -Command ^
  "$ErrorActionPreference = 'Stop';" ^
  "if (-not (Test-Path Env:SPRING_DATASOURCE_PASSWORD)) {" ^
  "  $secret = Read-Host 'Nhap mat khau MySQL (mac dinh user root)' -AsSecureString;" ^
  "  $env:SPRING_DATASOURCE_PASSWORD = [System.Net.NetworkCredential]::new('', $secret).Password;" ^
  "};" ^
  "& .\mvnw.cmd spring-boot:run; exit $LASTEXITCODE"

set "GAME_EXIT_CODE=%ERRORLEVEL%"
if not "%GAME_EXIT_CODE%"=="0" pause
exit /b %GAME_EXIT_CODE%
