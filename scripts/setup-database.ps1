# SafeVoice MySQL database setup script
# Usage: .\scripts\setup-database.ps1 [-Password "root"]

param(
    [string]$Password = "",
    [string]$Host = "localhost",
    [int]$Port = 3306,
    [string]$User = "root"
)

$ErrorActionPreference = "Stop"
$projectRoot = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$sqlFile = Join-Path $projectRoot "src\main\resources\sql\init.sql"

$mysqlCandidates = @(
    "C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe",
    "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe",
    "C:\Program Files\MariaDB 12.3\bin\mysql.exe",
    "C:\xampp\mysql\bin\mysql.exe"
)

$mysqlExe = $mysqlCandidates | Where-Object { Test-Path $_ } | Select-Object -First 1

if (-not $mysqlExe) {
    $found = Get-Command mysql -ErrorAction SilentlyContinue
    if ($found) { $mysqlExe = $found.Source }
}

if (-not $mysqlExe) {
    Write-Error "MySQL client not found. Install MySQL Server or add mysql.exe to PATH."
}

Write-Host "Using MySQL client: $mysqlExe"
Write-Host "Initializing SafeVoice database from: $sqlFile"

if ($Password) {
    $env:MYSQL_PWD = $Password
}
& $mysqlExe -h $Host -P $Port -u $User --default-character-set=utf8mb4 -e "source $($sqlFile -replace '\\','/')"

if ($LASTEXITCODE -eq 0) {
    Write-Host "Database setup completed successfully."
} else {
    Write-Error "Database setup failed with exit code $LASTEXITCODE"
}
