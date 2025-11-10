$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Path $PSCommandPath -Parent
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $scriptDir ".."))
$frontendDir = Join-Path $repoRoot "frontend"

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "   Build do Frontend Angular" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

if (-not (Test-Path $frontendDir)) {
    Write-Host "Diretorio frontend nao encontrado!" -ForegroundColor Red
    exit 1
}

cd $frontendDir

if (-not (Test-Path "node_modules")) {
    Write-Host "Instalando dependencias do npm..." -ForegroundColor Yellow
    npm install
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Erro ao instalar dependencias!" -ForegroundColor Red
        exit 1
    }
}

Write-Host "Compilando Angular..." -ForegroundColor Yellow
npm run build -- --configuration production

if ($LASTEXITCODE -ne 0) {
    Write-Host "Erro ao compilar o frontend!" -ForegroundColor Red
    exit 1
}

$distDir = Join-Path $frontendDir "dist"
if (Test-Path $distDir) {
    Write-Host ""
    Write-Host "Build concluido com sucesso!" -ForegroundColor Green
    Write-Host "Artefatos gerados em: $distDir" -ForegroundColor Green
} else {
    Write-Host "Erro: Diretorio dist nao encontrado!" -ForegroundColor Red
    exit 1
}

