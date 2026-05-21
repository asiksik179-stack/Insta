@echo off
chcp 65001 >nul 2>&1
setlocal EnableExtensions

rem --- Java: полный путь (не используем java из PATH — он часто сломан у Oracle) ---
set "JAVA_EXE="
if exist "C:\Program Files\Microsoft\jdk-11.0.16.101-hotspot\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Microsoft\jdk-11.0.16.101-hotspot"
    set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
)
if not defined JAVA_EXE if exist "C:\Program Files\Eclipse Adoptium\jdk-11.0.25.9-hotspot\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-11.0.25.9-hotspot"
    set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
)
if not defined JAVA_EXE if exist "C:\Program Files\Java\jdk-17\bin\java.exe" (
    set "JAVA_HOME=C:\Program Files\Java\jdk-17"
    set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
)

if not defined JAVA_EXE (
    echo.
    echo [ОШИБКА] Рабочая Java не найдена.
    echo Установите JDK 11: https://adoptium.net/temurin/releases/?version=11
    echo.
    pause
    exit /b 1
)

rem --- Папка проекта ---
set "MAVEN_PROJECTBASEDIR=%~dp0"
if "%MAVEN_PROJECTBASEDIR:~-1%"=="\" set "MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR:~0,-1%"

set "WRAPPER_JAR=%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"

if not exist "%WRAPPER_JAR%" (
    echo Скачивание Maven Wrapper...
    powershell -NoProfile -ExecutionPolicy Bypass -File "%MAVEN_PROJECTBASEDIR%\download-wrapper.ps1"
    if errorlevel 1 (
        echo Не удалось скачать wrapper.
        pause
        exit /b 1
    )
)

echo Java: %JAVA_EXE%
echo Проект: %MAVEN_PROJECTBASEDIR%
echo.

if defined JAVA_HOME set "PATH=%JAVA_HOME%\bin;%PATH%"

"%JAVA_EXE%" -classpath "%WRAPPER_JAR%" "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" org.apache.maven.wrapper.MavenWrapperMain %*
set "ERR=%ERRORLEVEL%"
if not "%ERR%"=="0" pause
exit /b %ERR%
