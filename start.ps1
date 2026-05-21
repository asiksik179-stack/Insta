# Запуск Insta (PowerShell) — обходит сломанный java в PATH
$ErrorActionPreference = "Stop"
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8

$ProjectDir = $PSScriptRoot
$JavaCandidates = @(
    "C:\Program Files\Microsoft\jdk-11.0.16.101-hotspot\bin\java.exe",
    "C:\Program Files\Eclipse Adoptium\jdk-11.0.25.9-hotspot\bin\java.exe",
    "C:\Program Files\Java\jdk-17\bin\java.exe"
)

$JavaExe = $JavaCandidates | Where-Object { Test-Path $_ } | Select-Object -First 1
if (-not $JavaExe) {
    Write-Host ""
    Write-Host "[ОШИБКА] Java не найдена. Установите JDK 11:" -ForegroundColor Red
    Write-Host "https://adoptium.net/temurin/releases/?version=11"
    Write-Host ""
    Read-Host "Нажмите Enter"
    exit 1
}

$env:JAVA_HOME = Split-Path (Split-Path $JavaExe -Parent) -Parent
$WrapperJar = Join-Path $ProjectDir ".mvn\wrapper\maven-wrapper.jar"

if (-not (Test-Path $WrapperJar)) {
    Write-Host "Скачивание Maven Wrapper..."
    & (Join-Path $ProjectDir "download-wrapper.ps1")
}

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Insta — запуск сервера"
Write-Host "========================================"
Write-Host "Java:  $JavaExe"
Write-Host "Сайт:  http://localhost:8081/login.html"
Write-Host "Код подтверждения — в этом окне: [DEV] Verification code..."
Write-Host ""

$argsList = @(
    "-classpath", $WrapperJar,
    "-Dmaven.multiModuleProjectDirectory=$ProjectDir",
    "org.apache.maven.wrapper.MavenWrapperMain",
    "spring-boot:run"
)

Set-Location $ProjectDir
& $JavaExe @argsList
