param(
    [ValidateSet("local", "docker", "both")]
    [string]$Target = "local",
    
    [switch]$SkipTests
)

$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Path $PSCommandPath -Parent

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "   Build e Deploy Completo" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Target: $Target" -ForegroundColor Gray
Write-Host ""

$startTime = Get-Date

Write-Host "Compilando todos os artefatos..." -ForegroundColor Yellow
& "$scriptDir\build-all.ps1"
if ($LASTEXITCODE -ne 0) { 
    Write-Host "Erro durante o build!" -ForegroundColor Red
    exit 1 
}

if ($Target -eq "local" -or $Target -eq "both") {
    Write-Host ""
    Write-Host "Iniciando ambiente LOCAL..." -ForegroundColor Magenta
    & "$scriptDir\start-all.ps1"
}

if ($Target -eq "docker" -or $Target -eq "both") {
    Write-Host ""
    Write-Host "Iniciando ambiente DOCKER..." -ForegroundColor Magenta
    & "$scriptDir\rebuild-docker.ps1" -Service all -NoBuild -SkipLogs
}

$duration = (Get-Date) - $startTime

Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "Deploy concluido!" -ForegroundColor Green
Write-Host "Tempo total: $($duration.Minutes)m $($duration.Seconds)s" -ForegroundColor Gray
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""

if ($Target -eq "local" -or $Target -eq "both") {
    Write-Host "Servicos locais:" -ForegroundColor Cyan
    Write-Host "  WildFly:     http://localhost:9990" -ForegroundColor White
    Write-Host "  Backend API: http://localhost:8081" -ForegroundColor White
    Write-Host "  Frontend:    http://localhost:4200" -ForegroundColor White
}

if ($Target -eq "docker" -or $Target -eq "both") {
    Write-Host ""
    Write-Host "Servicos Docker:" -ForegroundColor Cyan
    Write-Host "  WildFly:     http://localhost:8080" -ForegroundColor White
    Write-Host "  Backend API: http://localhost:8081" -ForegroundColor White
    Write-Host "  Frontend:    http://localhost:4200" -ForegroundColor White
    Write-Host ""
    Write-Host "Ver logs: docker compose logs -f" -ForegroundColor Gray
    Write-Host "Parar tudo: docker compose down" -ForegroundColor Gray
}

