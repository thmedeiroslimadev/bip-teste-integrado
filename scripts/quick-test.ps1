# Script simples para ver testes rodando
# Uso: .\scripts\quick-test.ps1 backend
# Uso: .\scripts\quick-test.ps1 ejb

param(
    [Parameter(Mandatory=$true)]
    [ValidateSet("backend", "ejb")]
    [string]$Module
)

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "   EXECUTANDO TESTES: $Module" -ForegroundColor Cyan
Write-Host "========================================`n" -ForegroundColor Cyan

$dockerfile = "$Module-module/Dockerfile"

Write-Host "Dica: Use --no-cache para forcar reexecutar os testes`n" -ForegroundColor Yellow

# Executar e mostrar apenas linhas relevantes
docker build --progress=plain --target test -f $dockerfile . 2>&1 | ForEach-Object {
    $line = $_
    
    # Mostrar linhas de teste
    if ($line -match "Running com.example" -or 
        $line -match "Tests run:" -or 
        $line -match "BUILD SUCCESS" -or 
        $line -match "BUILD FAILURE" -or
        $line -match "Failures:" -or
        $line -match "test " -or
        $line -match "\[INFO\] ---") {
        
        if ($line -match "BUILD SUCCESS") {
            Write-Host $line -ForegroundColor Green
        }
        elseif ($line -match "BUILD FAILURE" -or $line -match "Failures:") {
            Write-Host $line -ForegroundColor Red
        }
        elseif ($line -match "Tests run:") {
            Write-Host $line -ForegroundColor Yellow
        }
        elseif ($line -match "Running") {
            Write-Host $line -ForegroundColor Cyan
        }
        else {
            Write-Host $line
        }
    }
}

if ($LASTEXITCODE -eq 0) {
    Write-Host "`n========================================" -ForegroundColor Green
    Write-Host "   TESTES PASSARAM!" -ForegroundColor Green
    Write-Host "========================================`n" -ForegroundColor Green
} else {
    Write-Host "`n========================================" -ForegroundColor Red
    Write-Host "   TESTES FALHARAM!" -ForegroundColor Red
    Write-Host "========================================`n" -ForegroundColor Red
    exit 1
}

