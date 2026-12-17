$ErrorActionPreference = "Stop"

Set-Location (Join-Path $PSScriptRoot "..")

docker compose up -d

if ($LASTEXITCODE -ne 0) {
    throw "Docker Compose startup failed"
}

$ready = $false

for ($i = 0; $i -lt 30; $i++) {
    docker exec vacation-kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server kafka:19092 --list 2>$null

    if ($LASTEXITCODE -eq 0) {
        $ready = $true
        break
    }

    Start-Sleep -Seconds 5
}

if (-not $ready) {
    throw "Kafka cluster is not ready"
}

& "$PSScriptRoot/create-topics.ps1"

docker compose ps

Write-Host "Infrastructure is ready."
