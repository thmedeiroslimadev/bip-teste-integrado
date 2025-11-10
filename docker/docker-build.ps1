$ErrorActionPreference = "Stop"

Write-Host "======================================" -ForegroundColor Cyan
Write-Host "  BIP - Build Docker Images" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "0. Preparando arquivos..." -ForegroundColor Yellow
$rootDir = Split-Path -Parent $PSScriptRoot
if (!(Test-Path "$rootDir\ejb-module\postgresql-42.7.1.jar")) {
    Copy-Item "$rootDir\tools\postgresql-42.7.1.jar" "$rootDir\ejb-module\" -Force
    Write-Host "   PostgreSQL driver copiado para ejb-module/" -ForegroundColor Cyan
}

Write-Host "1. Building Maven projects..." -ForegroundColor Yellow
$env:JAVA_HOME = "C:\Users\ThiagoMedeirosDeLima\java\jdk-17.0.15"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
cd $rootDir
mvn clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "Maven build failed!" -ForegroundColor Red
    exit 1
}

Write-Host "2. Building Docker images..." -ForegroundColor Yellow
docker-compose build --no-cache

if ($LASTEXITCODE -ne 0) {
    Write-Host "Docker build failed!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "Build completed successfully!" -ForegroundColor Green
Write-Host ""
Write-Host "Next steps:"
Write-Host "  1. Run: .\docker-up.ps1"
Write-Host "  2. Access: http://localhost:4200"

