param(
    [ValidateSet("backend", "wildfly", "frontend", "all")]
    [string]$Service = "all",
    
    [switch]$NoCache,
    
    [switch]$SkipLogs
)

$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Path $PSCommandPath -Parent
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $scriptDir ".."))

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "   Rebuild Docker Images (Multi-Stage)" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Docker vai compilar o codigo internamente com Java 17..." -ForegroundColor Gray
Write-Host ""

cd $repoRoot

Write-Host "ETAPA 1: Rebuild das imagens Docker..." -ForegroundColor Yellow
Write-Host ""

$buildArgs = @()
if ($NoCache) {
    $buildArgs += "--no-cache"
}

if ($Service -eq "all") {
    Write-Host "Rebuilding todas as imagens..." -ForegroundColor Cyan
    docker compose build @buildArgs
} else {
    Write-Host "Rebuilding imagem do $Service..." -ForegroundColor Cyan
    docker compose build @buildArgs $Service
}

if ($LASTEXITCODE -ne 0) {
    Write-Host "Erro ao fazer rebuild da imagem!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "ETAPA 2: Recriando containers..." -ForegroundColor Yellow
Write-Host ""

if ($Service -eq "all") {
    docker compose up -d --force-recreate
} else {
    docker compose up -d --force-recreate $Service
}

if ($LASTEXITCODE -ne 0) {
    Write-Host "Erro ao recriar containers!" -ForegroundColor Red
    exit 1
}

Write-Host ""
Write-Host "=========================================" -ForegroundColor Green
Write-Host "Rebuild concluido com sucesso!" -ForegroundColor Green
Write-Host "=========================================" -ForegroundColor Green
Write-Host ""

if (-not $SkipLogs) {
    Write-Host "Exibindo logs (Ctrl+C para sair)..." -ForegroundColor Gray
    Write-Host ""
    Start-Sleep -Seconds 2
    
    if ($Service -eq "all") {
        docker compose logs -f
    } else {
        docker compose logs -f $Service
    }
}

