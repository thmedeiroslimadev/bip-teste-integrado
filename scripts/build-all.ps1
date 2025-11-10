$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Path $PSCommandPath -Parent

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "   Build Completo de Todos os Modulos" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

$startTime = Get-Date

Write-Host "[1/3] Compilando EJB Module..." -ForegroundColor Magenta
& "$scriptDir\build-ejb.ps1"
if ($LASTEXITCODE -ne 0) { exit 1 }

Write-Host ""
Write-Host "[2/3] Compilando Backend Spring Boot..." -ForegroundColor Magenta
& "$scriptDir\build-backend.ps1"
if ($LASTEXITCODE -ne 0) { exit 1 }

Write-Host ""
Write-Host "[3/3] Compilando Frontend Angular..." -ForegroundColor Magenta
& "$scriptDir\build-frontend.ps1"
if ($LASTEXITCODE -ne 0) { exit 1 }

$duration = (Get-Date) - $startTime
Write-Host ""
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "Build completo finalizado!" -ForegroundColor Green
Write-Host "Tempo total: $($duration.Minutes)m $($duration.Seconds)s" -ForegroundColor Gray
Write-Host "=========================================" -ForegroundColor Cyan

