# PEM-сертификат для GitHub Secret SIGNING_PUBLIC_CERT_PEM или для клиента.
$ErrorActionPreference = "Stop"
$ks = Join-Path $PSScriptRoot "..\src\main\resources\signing.jks"
$pem = Join-Path $PSScriptRoot "..\signing-public.pem"
$pass = if ($env:SIGNING_KEYSTORE_PASSWORD) { $env:SIGNING_KEYSTORE_PASSWORD } else { "changeit" }

keytool -exportcert -alias app-signing -keystore $ks -storepass $pass -rfc -file $pem
Write-Host "Written: $pem"
Get-Content $pem
