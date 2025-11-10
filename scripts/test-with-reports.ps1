# Script para executar testes e gerar relatórios de cobertura
# Uso: .\scripts\test-with-reports.ps1 <modulo>
# Exemplo: .\scripts\test-with-reports.ps1 backend

param(
    [Parameter(Mandatory=$true)]
    [ValidateSet("backend", "ejb", "all")]
    [string]$Module
)

function Test-Module {
    param(
        [string]$ModuleName,
        [string]$Dockerfile
    )
    
    Write-Host "`n========================================" -ForegroundColor Cyan
    Write-Host "   Testando: $ModuleName" -ForegroundColor Cyan
    Write-Host "========================================`n" -ForegroundColor Cyan
    
    # Executar build até o stage de teste e package (para gerar relatórios)
    Write-Host "Executando testes..." -ForegroundColor Yellow
    docker build --target package -f $Dockerfile -t "${ModuleName}-test:latest" . 2>&1 | Tee-Object -Variable output
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "`n❌ Testes FALHARAM no $ModuleName!" -ForegroundColor Red
        
        # Extrair resumo de falhas
        $output | Select-String "Tests run:" | ForEach-Object {
            Write-Host $_.Line -ForegroundColor Red
        }
        
        return $false
    }
    
    Write-Host "`n✅ Testes PASSARAM no $ModuleName!" -ForegroundColor Green
    
    # Extrair resumo dos testes
    $testSummary = $output | Select-String "Tests run:"
    if ($testSummary) {
        Write-Host "`nResumo:" -ForegroundColor Cyan
        $testSummary | ForEach-Object {
            Write-Host "  $_" -ForegroundColor White
        }
    }
    
    # Criar container temporário para extrair relatórios
    Write-Host "`nExtraindo relatórios de cobertura..." -ForegroundColor Yellow
    
    $containerId = docker create "${ModuleName}-test:latest"
    
    # Criar diretório para relatórios
    $reportDir = "test-reports\$ModuleName"
    if (Test-Path $reportDir) {
        Remove-Item -Recurse -Force $reportDir
    }
    New-Item -ItemType Directory -Force -Path $reportDir | Out-Null
    
    # Copiar relatórios Surefire (resumo dos testes)
    docker cp "${containerId}:/app/${ModuleName}-module/target/surefire-reports" "$reportDir\" 2>$null
    
    # Copiar relatórios JaCoCo (cobertura de código) - só backend tem
    if ($ModuleName -eq "backend") {
        docker cp "${containerId}:/app/${ModuleName}-module/target/site/jacoco" "$reportDir\" 2>$null
        
        if (Test-Path "$reportDir\jacoco\index.html") {
            Write-Host "✅ Relatório de cobertura extraído!" -ForegroundColor Green
            Write-Host "   Abrir: $reportDir\jacoco\index.html" -ForegroundColor Cyan
        }
    }
    
    # Limpar container temporário
    docker rm $containerId | Out-Null
    
    if (Test-Path "$reportDir\surefire-reports") {
        Write-Host "✅ Relatórios de testes extraídos!" -ForegroundColor Green
        Write-Host "   Localização: $reportDir\surefire-reports\" -ForegroundColor Cyan
    }
    
    return $true
}

# Executar testes conforme módulo selecionado
$success = $true

if ($Module -eq "backend" -or $Module -eq "all") {
    $success = Test-Module -ModuleName "backend" -Dockerfile "backend-module/Dockerfile"
    if (-not $success) { 
        Write-Host "`n❌ Parando devido a falhas no backend" -ForegroundColor Red
        exit 1 
    }
}

if ($Module -eq "ejb" -or $Module -eq "all") {
    $success = Test-Module -ModuleName "ejb" -Dockerfile "ejb-module/Dockerfile"
    if (-not $success) { 
        Write-Host "`n❌ Parando devido a falhas no EJB" -ForegroundColor Red
        exit 1 
    }
}

Write-Host "`n========================================" -ForegroundColor Green
Write-Host "   ✅ TODOS OS TESTES PASSARAM!" -ForegroundColor Green
Write-Host "========================================`n" -ForegroundColor Green

Write-Host "Relatórios disponíveis em: test-reports\" -ForegroundColor Cyan
Write-Host "`nPara abrir o relatório de cobertura do backend:" -ForegroundColor Yellow
Write-Host "  Invoke-Item test-reports\backend\jacoco\index.html" -ForegroundColor White

