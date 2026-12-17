@echo off
cd /d "%~dp0"
where java >nul 2>nul
if errorlevel 1 (
  echo Java tidak ditemukan. Pasang JDK 25 lalu jalankan ulang.
  pause
  exit /b 1
)
for /f "tokens=3" %%v in ('java -version 2^>^&1 ^| findstr /i "version"') do set JV=%%~v
for /f "delims=. tokens=1" %%m in ("%JV%") do set JMAJOR=%%m
echo Java terdeteksi: %JV%
if %JMAJOR% LSS 25 (
  echo Proyek ini membutuhkan JDK 25 atau lebih baru. Ubah JAVA_HOME atau pasang JDK 25.
  pause
  exit /b 1
)
echo Mode lokal (database H2). Setelah muncul "Started App", buka http://localhost:8080
call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=lokal
pause
