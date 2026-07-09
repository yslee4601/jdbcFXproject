@echo off
rem ============================================================
rem  Shinhan FX mini-banking - build launcher
rem  Delegates to build.ps1 (PowerShell).
rem  Rationale: on this workspace volume, jar.exe's temp-file
rem  move step fails, so the JAR is assembled via .NET ZipArchive
rem  inside build.ps1 (same result: a runnable JAR + dist folder).
rem ============================================================
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build.ps1"
echo.
pause
