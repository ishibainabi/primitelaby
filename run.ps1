# Запуск сервера (работает даже если mvn spring-boot:run падает из-за кириллицы в пути)
$ErrorActionPreference = "Stop"
Set-Location $PSScriptRoot

if (Test-Path ".env") {
    Get-Content ".env" | ForEach-Object {
        if ($_ -match '^\s*([^#=]+)=(.*)$') {
            [Environment]::SetEnvironmentVariable($matches[1].Trim(), $matches[2].Trim(), 'Process')
        }
    }
} else {
    Write-Host "Нет файла .env — создай из .env.example" -ForegroundColor Red
    exit 1
}

Write-Host "Сборка JAR..." -ForegroundColor Cyan
.\mvnw.cmd -q package -DskipTests
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host "Запуск https://localhost:8085 ..." -ForegroundColor Green
java -jar target\antivirus-lab-server-1.0.0.jar
