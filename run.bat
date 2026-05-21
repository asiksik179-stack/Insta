@echo off
chcp 65001 >nul
cd /d "%~dp0"

if exist "C:\Program Files\Microsoft\jdk-11.0.16.101-hotspot" (
    set "JAVA_HOME=C:\Program Files\Microsoft\jdk-11.0.16.101-hotspot"
)

echo Пересборка под Java 11...
call mvnw.cmd clean compile -q
if errorlevel 1 (
    echo Ошибка сборки.
    pause
    exit /b 1
)

echo.
echo Запуск: http://localhost:8081/login.html
echo.
call mvnw.cmd spring-boot:run
pause
