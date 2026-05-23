# Хранилище ЭЦП для подписи тикетов (отдельно от keystore.p12 для HTTPS).
# Пароль по умолчанию changeit — задайте SIGNING_KEYSTORE_PASSWORD в .env.

$ErrorActionPreference = "Stop"
$out = Join-Path $PSScriptRoot "..\src\main\resources\signing.jks"
$pass = if ($env:SIGNING_KEYSTORE_PASSWORD) { $env:SIGNING_KEYSTORE_PASSWORD } else { "changeit" }

if (Test-Path $out) {
    Write-Host "Already exists: $out (delete manually to regenerate)"
    exit 0
}

keytool -genkeypair `
    -alias app-signing `
    -keyalg RSA `
    -keysize 2048 `
    -storetype JKS `
    -keystore $out `
    -storepass $pass `
    -keypass $pass `
    -validity 3650 `
    -dname "CN=Antivirus Lab Signing, OU=Dev, O=AntivirusLab, C=RU"

Write-Host "Created $out"
Write-Host "Export public cert for GitHub Secret:"
Write-Host "  keytool -exportcert -alias app-signing -keystore $out -storepass *** -rfc -file signing-public.pem"
