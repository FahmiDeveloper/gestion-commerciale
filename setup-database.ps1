<#
.SYNOPSIS
    Cree la base PostgreSQL gestion_commerciale et verifie la connexion.
.EXAMPLE
    .\setup-database.ps1 -DbPassword "votre_mot_de_passe_postgres"
.EXAMPLE
    $env:DB_PASSWORD = "votre_mot_de_passe_postgres"; .\setup-database.ps1
#>
param(
    [string] $DbHost = '127.0.0.1',
    [string] $DbPort = '5432',
    [string] $DbUser = 'postgres',
    [string] $DbName = 'gestion_commerciale',
    [string] $DbPassword = $env:DB_PASSWORD
)

$ErrorActionPreference = 'Stop'

if (-not $DbPassword) {
    $secure = Read-Host "Mot de passe PostgreSQL pour l'utilisateur '$DbUser'" -AsSecureString
    $DbPassword = [System.Net.NetworkCredential]::new('', $secure).Password
}

$psql = (Get-Command psql -ErrorAction SilentlyContinue).Source
if (-not $psql) {
    $candidates = @(
        'C:\Program Files\PostgreSQL\18\bin\psql.exe',
        'C:\Program Files\PostgreSQL\17\bin\psql.exe',
        'C:\Program Files\PostgreSQL\16\bin\psql.exe',
        'C:\Program Files\PostgreSQL\15\bin\psql.exe'
    )
    foreach ($candidate in $candidates) {
        if (Test-Path $candidate) { $psql = $candidate; break }
    }
}
if (-not $psql) {
    throw "psql introuvable. Installez PostgreSQL ou ajoutez son dossier 'bin' au PATH."
}

$env:PGPASSWORD = $DbPassword
try {
    $test = & $psql -h $DbHost -p $DbPort -U $DbUser -d postgres -tAc 'SELECT 1' 2>&1
    if ($LASTEXITCODE -ne 0 -or ($test | Select-Object -Last 1).Trim() -ne '1') {
        throw "Connexion impossible a PostgreSQL ($DbUser@$DbHost`:$DbPort) : $test"
    }

    $exists = (& $psql -h $DbHost -p $DbPort -U $DbUser -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname = '$DbName'" | Select-Object -Last 1).Trim()
    if ($exists -eq '1') {
        Write-Host "La base '$DbName' existe deja." -ForegroundColor Green
    } else {
        & $psql -h $DbHost -p $DbPort -U $DbUser -d postgres -c "CREATE DATABASE $DbName;" | Out-Null
        Write-Host "Base '$DbName' creee." -ForegroundColor Green
    }

    Write-Host ''
    Write-Host 'Prochaine etape: demarrer le backend (il creera les tables automatiquement).' -ForegroundColor Cyan
    Write-Host '  cd backend' -ForegroundColor White
    Write-Host '  .\mvnw.cmd spring-boot:run' -ForegroundColor White
    Write-Host ''
    Write-Host 'Si votre mot de passe PostgreSQL n''est pas "postgres", mettez-le dans backend/src/main/resources/application.yml' -ForegroundColor DarkGray
}
finally {
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
}
