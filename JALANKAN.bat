@echo off
cd /d "%~dp0"
echo Mode lokal (database H2). Setelah muncul "Started App", buka http://localhost:8080
call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=lokal
pause
