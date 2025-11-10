$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Path $PSCommandPath -Parent
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $scriptDir ".."))

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "   Build do EJB Module" -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

cd $repoRoot

Write-Host "Compilando ejb-module..." -ForegroundColor Yellow
mvn clean package -DskipTests -pl ejb-module -am

if ($LASTEXITCODE -ne 0) {
    Write-Host "Erro ao compilar o EJB!" -ForegroundColor Red
    exit 1
}

$jarFile = Join-Path $repoRoot "ejb-module\target\ejb-module.jar"
if (Test-Path $jarFile) {
    Write-Host ""
    Write-Host "Build concluido com sucesso!" -ForegroundColor Green
    Write-Host "JAR gerado: $jarFile" -ForegroundColor Green
    
    $fileInfo = Get-Item $jarFile
    Write-Host "Tamanho: $([math]::Round($fileInfo.Length / 1MB, 2)) MB" -ForegroundColor Gray
} else {
    Write-Host "Erro: JAR nao encontrado!" -ForegroundColor Red
    exit 1
}

