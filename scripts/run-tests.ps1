# Script para executar testes mostrando output detalhado
# Uso: .\scripts\run-tests.ps1 <modulo>
# Exemplo: .\scripts\run-tests.ps1 backend

param(
    [Parameter(Mandatory=$true)]
    [ValidateSet("backend", "ejb", "all")]
    [string]$Module
)

function Run-Tests {
    param(
        [string]$ModuleName,
        [string]$Dockerfile
    )
    
    Write-Host "`n========================================" -ForegroundColor Cyan
    Write-Host "   TESTANDO: $ModuleName" -ForegroundColor Cyan
    Write-Host "========================================`n" -ForegroundColor Cyan
    
    Write-Host "Executando testes (com cache, rapido)...`n" -ForegroundColor Yellow
    
    # Executar com --progress=plain para ver output detalhado
    $output = docker build --progress=plain --target test -f $Dockerfile . 2>&1
    
    # Mostrar apenas as linhas relevantes
    $output | Where-Object { 
        $_ -match "Running com.example" -or 
        $_ -match "Tests run:" -or 
        $_ -match "BUILD SUCCESS" -or 
        $_ -match "BUILD FAILURE" -or
        $_ -match "Failures:" -or
        $_ -match "Errors:"
    } | ForEach-Object {
        if ($_ -match "BUILD SUCCESS") {
            Write-Host $_ -ForegroundColor Green
        }
        elseif ($_ -match "BUILD FAILURE" -or $_ -match "Failures:" -or $_ -match "Errors:") {
            Write-Host $_ -ForegroundColor Red
        }
        elseif ($_ -match "Tests run:") {
            Write-Host $_ -ForegroundColor Yellow
        }
        else {
            Write-Host $_ -ForegroundColor White
        }
    }
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "`n❌ TESTES FALHARAM!" -ForegroundColor Red
        Write-Host "`nMostrando últimas 30 linhas do output completo:" -ForegroundColor Yellow
        $output | Select-Object -Last 30 | ForEach-Object { Write-Host $_ -ForegroundColor Gray }
        return $false
    }
    
    Write-Host "`n✅ TODOS OS TESTES PASSARAM!" -ForegroundColor Green
    return $true
}

function Run-Tests-NoCache {
    param(
        [string]$ModuleName,
        [string]$Dockerfile
    )
    
    Write-Host "`n========================================" -ForegroundColor Cyan
    Write-Host "   TESTANDO (SEM CACHE): $ModuleName" -ForegroundColor Cyan
    Write-Host "========================================`n" -ForegroundColor Cyan
    
    Write-Host "Executando testes (sem cache, pode demorar)...`n" -ForegroundColor Yellow
    
    # Executar SEM CACHE
    docker build --no-cache --progress=plain --target test -f $Dockerfile . 2>&1 | Tee-Object -Variable output | ForEach-Object {
        if ($_ -match "Running com.example" -or $_ -match "Tests run:" -or $_ -match "BUILD") {
            if ($_ -match "BUILD SUCCESS") {
                Write-Host $_ -ForegroundColor Green
            }
            elseif ($_ -match "BUILD FAILURE") {
                Write-Host $_ -ForegroundColor Red
            }
            elseif ($_ -match "Tests run:") {
                Write-Host $_ -ForegroundColor Yellow
            }
            else {
                Write-Host $_ -ForegroundColor White
            }
        }
    }
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host "`n❌ TESTES FALHARAM!" -ForegroundColor Red
        return $false
    }
    
    Write-Host "`n✅ TODOS OS TESTES PASSARAM!" -ForegroundColor Green
    return $true
}

# Perguntar se quer usar cache ou nao
Write-Host "`nComo deseja executar os testes?" -ForegroundColor Cyan
Write-Host "1. Com cache (RAPIDO - usa builds anteriores)" -ForegroundColor White
Write-Host "2. Sem cache (LENTO - forca reexecutar tudo)" -ForegroundColor White
$choice = Read-Host "`nEscolha (1 ou 2)"

$useCache = ($choice -eq "1")

Write-Host "`nResumo da execucao:" -ForegroundColor Cyan
Write-Host "  Modulo: $Module" -ForegroundColor White
Write-Host "  Cache: $(if ($useCache) { 'SIM' } else { 'NAO' })" -ForegroundColor White

# Executar testes conforme modulo selecionado
$success = $true

if ($Module -eq "backend" -or $Module -eq "all") {
    if ($useCache) {
        $success = Run-Tests -ModuleName "backend" -Dockerfile "backend-module/Dockerfile"
    } else {
        $success = Run-Tests-NoCache -ModuleName "backend" -Dockerfile "backend-module/Dockerfile"
    }
    
    if (-not $success) { 
        Write-Host "`n❌ Parando devido a falhas no backend" -ForegroundColor Red
        exit 1 
    }
}

if ($Module -eq "ejb" -or $Module -eq "all") {
    if ($useCache) {
        $success = Run-Tests -ModuleName "ejb" -Dockerfile "ejb-module/Dockerfile"
    } else {
        $success = Run-Tests-NoCache -ModuleName "ejb" -Dockerfile "ejb-module/Dockerfile"
    }
    
    if (-not $success) { 
        Write-Host "`n❌ Parando devido a falhas no EJB" -ForegroundColor Red
        exit 1 
    }
}

Write-Host "`n========================================" -ForegroundColor Green
Write-Host "   SUCESSO TOTAL!" -ForegroundColor Green
Write-Host "========================================`n" -ForegroundColor Green

