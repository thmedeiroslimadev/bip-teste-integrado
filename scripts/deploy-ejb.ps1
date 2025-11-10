$scriptDir = Split-Path -Path $PSCommandPath -Parent
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $scriptDir ".."))
$wildflyVersion = "31.0.0.Final"
$wildflyDir = Join-Path $repoRoot "wildfly-$wildflyVersion"
$ejbJar = Join-Path $repoRoot "ejb-module\target\ejb-module.jar"
$deploymentsDir = Join-Path $wildflyDir "standalone\deployments"

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "Deploy do EJB" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host ""

if (-not (Test-Path $wildflyDir)) {
    Write-Host "WildFly nao encontrado. Execute .\scripts\setup-wildfly.ps1" -ForegroundColor Red
    exit 1
}

if (-not (Test-Path $ejbJar)) {
    Write-Host "Arquivo $ejbJar nao encontrado." -ForegroundColor Red
    Write-Host "Execute 'mvn clean install' antes de fazer deploy." -ForegroundColor Yellow
    exit 1
}

try {
    Copy-Item -Path $ejbJar -Destination $deploymentsDir -Force
    Write-Host "Artefato copiado para $deploymentsDir" -ForegroundColor Green
    Write-Host "Acompanhe os logs do WildFly para verificar o deploy." -ForegroundColor Yellow
    exit 0
} catch {
    Write-Host "Erro ao copiar artefato: $_" -ForegroundColor Red
    exit 1
}
