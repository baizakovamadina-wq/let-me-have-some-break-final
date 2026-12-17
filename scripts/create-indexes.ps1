$ErrorActionPreference = "Stop"

Set-Location (Join-Path $PSScriptRoot "..")

Get-Content database/request-indexes.sql |
docker exec -i vacation-request-db psql -v ON_ERROR_STOP=1 -U request_user -d vacation_request_db
if ($LASTEXITCODE -ne 0) { throw "Request indexes failed" }

Get-Content database/balance-indexes.sql |
docker exec -i vacation-balance-db psql -v ON_ERROR_STOP=1 -U balance_user -d vacation_balance_db
if ($LASTEXITCODE -ne 0) { throw "Balance indexes failed" }

Get-Content database/calendar-indexes.sql |
docker exec -i absence-calendar-db psql -v ON_ERROR_STOP=1 -U calendar_user -d absence_calendar_db
if ($LASTEXITCODE -ne 0) { throw "Calendar indexes failed" }

Get-Content database/notification-indexes.sql |
docker exec -i notification-db psql -v ON_ERROR_STOP=1 -U notification_user -d notification_db
if ($LASTEXITCODE -ne 0) { throw "Notification indexes failed" }

Write-Host "Database indexes are ready."
