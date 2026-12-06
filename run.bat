@echo off
setlocal
cd /d "%~dp0"

set "MAIN_CLASS=com.pos.MainLauncher"
if /I "%~1"=="kiosk" set "MAIN_CLASS=com.pos.kiosk.KioskApp"
if /I "%~1"=="kasir" set "MAIN_CLASS=com.pos.kasir.KasirApp"
if /I "%~1"=="admin" set "MAIN_CLASS=com.pos.admin.AdminApp"

echo Menjalankan Fore Coffee POS (%MAIN_CLASS%)...
mvn compile exec:java -Dexec.mainClass="%MAIN_CLASS%"
if errorlevel 1 (
    echo.
    echo Gagal menjalankan aplikasi. Pastikan JDK 17+ dan Maven tersedia di PATH.
    pause
)
endlocal
