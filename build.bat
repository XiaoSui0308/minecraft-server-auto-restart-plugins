@echo off
:: This is a dummy line to avoid BOM issues
echo Starting AutoStop Builder...
powershell -ExecutionPolicy Bypass -File "%~dp0build.ps1"
if %errorlevel% neq 0 (
    echo.
    echo PowerShell script failed to start.
    pause
)
