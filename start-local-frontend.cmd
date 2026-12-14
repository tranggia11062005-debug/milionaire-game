@echo off
setlocal
cd /d "%~dp0millionaire-game_frontend" || exit /b 1

if not defined GAME_NODE_EXE (
  where.exe node.exe >nul 2>&1
  if errorlevel 1 (
    set "GAME_NODE_EXE=%ProgramFiles%\WindowsApps\OpenAI.CodexPrimaryRuntime.v26-1210-742-0_26.1210.742.0_x64__3k8sg7r9htsxt\dependencies\node\bin\node.exe"
  ) else (
    set "GAME_NODE_EXE=node.exe"
  )
)

"%GAME_NODE_EXE%" --version >nul 2>&1
if errorlevel 1 (
  echo Khong tim thay Node.js. Hay cai Node.js hoac dat bien GAME_NODE_EXE toi node.exe.
  pause
  exit /b 1
)

if not exist "node_modules\vite\bin\vite.js" (
  where.exe npm.cmd >nul 2>&1
  if errorlevel 1 (
    echo Chua co thu vien frontend. Hay cai Node.js kem npm roi mo lai file nay.
    pause
    exit /b 1
  )
  call npm.cmd ci
  if errorlevel 1 (
    pause
    exit /b 1
  )
)

echo Mo http://localhost:5173 khi Vite bao ready.
"%GAME_NODE_EXE%" "node_modules\vite\bin\vite.js" --port 5173 --strictPort
set "GAME_EXIT_CODE=%ERRORLEVEL%"
if not "%GAME_EXIT_CODE%"=="0" pause
exit /b %GAME_EXIT_CODE%
