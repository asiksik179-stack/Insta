$ErrorActionPreference = "Stop"
$projectDir = $PSScriptRoot
$wrapperDir = Join-Path $projectDir ".mvn\wrapper"
$wrapperJar = Join-Path $wrapperDir "maven-wrapper.jar"
$propertiesFile = Join-Path $wrapperDir "maven-wrapper.properties"

if (-not (Test-Path $wrapperDir)) {
    New-Item -ItemType Directory -Path $wrapperDir -Force | Out-Null
}

$wrapperUrl = "https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.3.2/maven-wrapper-3.3.2.jar"
if (Test-Path $propertiesFile) {
    $props = Get-Content $propertiesFile | Where-Object { $_ -match "^wrapperUrl=" }
    if ($props) {
        $wrapperUrl = ($props -split "=", 2)[1].Trim()
    }
}

Write-Host "Downloading maven-wrapper.jar ..."
Invoke-WebRequest -Uri $wrapperUrl -OutFile $wrapperJar -UseBasicParsing
Write-Host "Done: $wrapperJar"
