@echo off
chcp 65001 >nul
cd /d "%~dp0"
if exist "C:\Program Files\Microsoft\jdk-11.0.16.101-hotspot" (
    set "JAVA_HOME=C:\Program Files\Microsoft\jdk-11.0.16.101-hotspot"
)
echo Очистка и пересборка (Java 11)...
call mvnw.cmd clean compile -DskipTests
pause
