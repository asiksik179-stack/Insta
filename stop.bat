@echo off
chcp 65001 >nul
echo Остановка Insta (Java на порту 8081)...
echo.

for /f "tokens=5" %%a in ('netstat -ano ^| findstr ":8081" ^| findstr "LISTENING"') do (
    echo Завершаю PID %%a ...
    taskkill /PID %%a /F 2>nul
)

timeout /t 2 /nobreak >nul
echo Готово. Запустите снова: run.bat
echo.
pause
