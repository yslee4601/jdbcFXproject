@echo off
chcp 65001 >nul
rem ============================================================
rem  Shinhan FX mini-banking - run
rem  - uses db.properties in this folder for DB connection
rem  - lib/ojdbc8.jar is loaded via JAR manifest Class-Path
rem  - chcp 65001 + file.encoding=UTF-8 for Korean console output
rem ============================================================
cd /d "%~dp0"
java -Dfile.encoding=UTF-8 -jar shinhan-fx.jar
echo.
pause
