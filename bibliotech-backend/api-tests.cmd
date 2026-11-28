@echo off
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0api-tests.ps1" %*
exit /b %ERRORLEVEL%