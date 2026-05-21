@echo off
chcp 65001 >nul
cd /d "%~dp0"

if exist application-local.properties (
    echo Файл application-local.properties уже есть.
    notepad application-local.properties
    exit /b 0
)

copy application-local.properties.example application-local.properties >nul
echo.
echo Создан файл: application-local.properties
echo.
echo 1. Включите 2FA в Google: https://myaccount.google.com/security
echo 2. Создайте пароль приложения: https://myaccount.google.com/apppasswords
echo 3. Вставьте пароль в открывшийся файл (16 символов, без пробелов)
echo 4. Сохраните и перезапустите run.bat
echo.
notepad application-local.properties
pause
