$ErrorActionPreference = "Stop"
$base = "http://localhost:8081/api/employees"

$existing = Invoke-RestMethod -Uri $base

if ($existing.Count -gt 0) {
    Write-Host "Employees already exist. Seed skipped."
    exit 0
}

function New-Employee {
    param($name, $email, $department, $position, $role, $managerId)

    $body = @{
        fullName = $name
        email = $email
        department = $department
        position = $position
        role = $role
        hireDate = "2025-06-01"
        managerId = $managerId
    } | ConvertTo-Json

    Invoke-RestMethod -Method Post -Uri $base `
        -ContentType "application/json; charset=utf-8" `
        -Body ([System.Text.Encoding]::UTF8.GetBytes($body))
}

$founder = New-Employee "Akhmetov Askar Nurlanovich" "founder@example.com" "Management" "Founder" "FOUNDER" $null

$ceo = New-Employee "Serikova Aidana Maratovna" "ceo@example.com" "Management" "CEO" "CEO" $founder.id

$hr = New-Employee "Volkova Alina Sergeevna" "hr@example.com" "HR" "HR Manager" "HR" $ceo.id

$dev = New-Employee "Omarov Timur Adilbekovich" "devhead@example.com" "Development" "Head of Development" "DEPARTMENT_HEAD" $ceo.id

$analytics = New-Employee "Sadykova Aruzhan Erlanovna" "analyticshead@example.com" "Analytics" "Head of Analytics" "DEPARTMENT_HEAD" $ceo.id

New-Employee "Karimov Ruslan Rustamovich" "ruslan@example.com" "Development" "Java Developer" "EMPLOYEE" $dev.id

New-Employee "Ivanova Anna Dmitrievna" "anna@example.com" "Analytics" "Business Analyst" "EMPLOYEE" $analytics.id

New-Employee "Sokolov Roman Alexandrovich" "roman@example.com" "Development" "Software Developer" "EMPLOYEE" $dev.id

New-Employee "Alieva Tomiris Iskanderovna" "tomiris@example.com" "Analytics" "Data Analyst" "EMPLOYEE" $analytics.id

Write-Host "Demo employees created successfully."
