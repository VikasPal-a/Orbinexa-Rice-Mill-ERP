@echo off
cd /d "%~dp0backend"
echo Checking port 8080...
for /f "tokens=5" %%a in ('netstat -aon ^| findstr :8080 ^| findstr LISTENING') do (
    echo Killing existing process on port 8080 (PID %%a)...
    taskkill /F /PID %%a >nul 2>&1
)
echo Starting Spring Boot Backend...
mvn spring-boot:run

