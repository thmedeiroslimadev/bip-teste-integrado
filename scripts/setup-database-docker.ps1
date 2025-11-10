$scriptDir = Split-Path -Path $PSCommandPath -Parent
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $scriptDir ".."))
$composeFile = Join-Path $repoRoot "docker-compose.yml"
$originalDir = Get-Location

function Invoke-Compose {
    param([string[]]$ComposeArgs)

    $composeExe = Get-Command docker-compose -ErrorAction SilentlyContinue
    if ($composeExe) {
        & docker-compose @ComposeArgs
    } else {
        & docker @('compose') + $ComposeArgs
    }
}

try {
    Set-Location $repoRoot

    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "   PostgreSQL via Docker Compose         " -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host ""

    if (-not (Test-Path $composeFile)) {
        Write-Host "Arquivo docker-compose.yml nao encontrado em $composeFile" -ForegroundColor Red
        return
    }

    $dockerCmd = Get-Command docker -ErrorAction SilentlyContinue
    if (-not $dockerCmd) {
        Write-Host "Docker nao encontrado no PATH." -ForegroundColor Red
        Write-Host "Instale o Docker Desktop e tente novamente." -ForegroundColor Yellow
        return
    }

    try {
        docker info | Out-Null
    } catch {
        Write-Host "Docker parece nao estar em execucao." -ForegroundColor Red
        Write-Host "Inicie o Docker Desktop e execute o script novamente." -ForegroundColor Yellow
        return
    }

    Write-Host "Verificando containers existentes..." -ForegroundColor Yellow
    $existing = docker ps -a --filter "name=bip-postgres" --format "{{.Names}}"
    if ($existing -eq "bip-postgres") {
        Write-Host "Removendo container antigo bip-postgres..." -ForegroundColor Yellow
        docker stop bip-postgres | Out-Null
        docker rm bip-postgres | Out-Null
    }

    Write-Host "Iniciando PostgreSQL (imagem postgres:16-alpine)..." -ForegroundColor Green
    Invoke-Compose -ComposeArgs @('-f', $composeFile, 'up', '-d')
    if ($LASTEXITCODE -ne 0) {
        throw "Docker Compose retornou codigo $LASTEXITCODE"
    }

    Write-Host "Aguardando PostgreSQL ficar pronto..." -ForegroundColor Yellow
    $maxAttempts = 30
    for ($i = 1; $i -le $maxAttempts; $i++) {
        docker exec bip-postgres pg_isready -U postgres | Out-Null
        if ($LASTEXITCODE -eq 0) { break }
        Start-Sleep -Seconds 2
    }

    if ($LASTEXITCODE -ne 0) {
        throw "Nao foi possivel verificar readiness do PostgreSQL. Veja docker logs bip-postgres"
    }

    Write-Host "PostgreSQL esta pronto em localhost:5432 (database: beneficios)." -ForegroundColor Green
    Write-Host "Usuario: postgres | Senha: postgres" -ForegroundColor Cyan
} catch {
    Write-Host "Erro: $_" -ForegroundColor Red
} finally {
    Set-Location $originalDir
}
