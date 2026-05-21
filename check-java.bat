@echo off
chcp 65001 >nul
echo === Проверка Java ===
echo.

echo 1. java из PATH (часто сломан):
where java 2>nul
java -version 2>nul
if errorlevel 1 echo    [НЕ РАБОТАЕТ - это нормально, используйте start.ps1]
echo.

echo 2. Microsoft JDK 11 (нужна эта):
set "J=C:\Program Files\Microsoft\jdk-11.0.16.101-hotspot\bin\java.exe"
if exist "%J%" (
    "%J%" -version
    echo    [OK]
) else (
    echo    [НЕ НАЙДЕНА] %J%
)
echo.
pause
