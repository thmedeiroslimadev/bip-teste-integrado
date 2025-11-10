param(
    [switch]$StartDatabase,
    [switch]$BuildEjb,
    [switch]$SkipDeploy,
    [int]$BackendPort = 8081,
    [int]$FrontendPort = 4200,
    [string]$JavaHome
)

$scriptDir = Split-Path -Path $PSCommandPath -Parent
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $scriptDir ".."))
$frontendDir = Join-Path $repoRoot "frontend"
$wildflyVersion = "31.0.0.Final"
$wildflyDir = Join-Path $repoRoot "wildfly-$wildflyVersion"
$deploymentsDir = Join-Path $wildflyDir "standalone\deployments"
$ejbJar = Join-Path $repoRoot "ejb-module\target\ejb-module.jar"
$deploymentMarker = Join-Path $deploymentsDir "ejb-module.jar.deployed"
$deploymentFailed = Join-Path $deploymentsDir "ejb-module.jar.failed"

function Start-NewWindow {
    param(
        [string]$Title,
        [string]$Command
    )

    Start-Process -FilePath "powershell.exe" -ArgumentList "-NoExit", "-Command", $Command | Out-Null
    Write-Host "$Title iniciado em nova janela." -ForegroundColor Green
}

function Invoke-Maven {
    param([string[]]$Arguments)

    $original = Get-Location
    try {
        Set-Location $repoRoot
        mvn @Arguments
    } finally {
        Set-Location $original
    }
}

function Ensure-EjbJar {
    param([switch]$ForceBuild)

    if ($ForceBuild -or -not (Test-Path $ejbJar)) {
        Write-Host "Compilando modulo EJB (mvn clean install -DskipTests -pl ejb-module -am)..." -ForegroundColor Cyan
        Invoke-Maven -Arguments @("clean", "install", "-DskipTests", "-pl", "ejb-module", "-am")
    }

    if (-not (Test-Path $ejbJar)) {
        throw "Arquivo $ejbJar nao encontrado apos o build."
    }
}

function Wait-ForWildFly {
    param(
        [int]$Retries = 30,
        [int]$DelaySeconds = 5
    )

    Write-Host "Aguardando WildFly iniciar..." -ForegroundColor Cyan
    for ($i = 1; $i -le $Retries; $i++) {
        try {
            $tcpClient = New-Object System.Net.Sockets.TcpClient
            $tcpClient.Connect("127.0.0.1", 8080)
            $tcpClient.Close()
            
            Write-Host "WildFly esta em execucao." -ForegroundColor Green
            Start-Sleep -Seconds 3
            return
        } catch {
        }
        
        if ($i -eq 1 -or $i % 5 -eq 0) {
            Write-Host "  Tentativa $i de $Retries..." -ForegroundColor Yellow
        }
        
        Start-Sleep -Seconds $DelaySeconds
    }

    throw "Timeout aguardando WildFly iniciar. Verifique os logs na janela correspondente."
}

function Wait-ForDeployment {
    param([int]$Retries = 30, [int]$DelaySeconds = 2)

    for ($i = 1; $i -le $Retries; $i++) {
        if (Test-Path $deploymentFailed) {
            throw "Falha no deploy do EJB (arquivo .failed encontrado em $deploymentFailed)"
        }

        if (Test-Path $deploymentMarker) {
            Write-Host "EJB implantado com sucesso." -ForegroundColor Green
            return
        }

        Start-Sleep -Seconds $DelaySeconds
    }

    throw "Timeout aguardando WildFly processar o deploy do EJB. Verifique o console do servidor."
}

function Deploy-Ejb {
    Write-Host "Realizando deploy do modulo EJB..." -ForegroundColor Cyan
    & (Join-Path $scriptDir "deploy-ejb.ps1")
    if ($LASTEXITCODE -ne 0) {
        throw "deploy-ejb.ps1 retornou codigo $LASTEXITCODE"
    }
    Wait-ForDeployment
}

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "   Iniciando componentes do sistema       " -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

if ($StartDatabase) {
    Write-Host "Provisionando PostgreSQL (Docker Compose)..." -ForegroundColor Cyan
    & (Join-Path $scriptDir "setup-database-docker.ps1")
}

$wildflyCommand = "cd '$repoRoot'; .\\scripts\\start-wildfly.ps1"
Start-NewWindow -Title "WildFly" -Command $wildflyCommand

Wait-ForWildFly

if (-not $SkipDeploy) {
    Ensure-EjbJar -ForceBuild:$BuildEjb
    Deploy-Ejb
} else {
    Write-Host "Deploy automatico do EJB pulado (--SkipDeploy)." -ForegroundColor Yellow
}

$backendCommand = "cd '$repoRoot'; .\\scripts\\start-backend.ps1 -Port $BackendPort"
if ($JavaHome) {
    $escapedJavaHome = $JavaHome.Replace("'", "''")
    $backendCommand += " -JavaHome '$escapedJavaHome'"
}
Start-NewWindow -Title "Backend Spring Boot" -Command $backendCommand

$frontendCommand = "cd '$frontendDir'; npm start -- --port $FrontendPort"
Start-NewWindow -Title "Frontend Angular" -Command $frontendCommand

Write-Host ""
Write-Host "WildFly:      http://localhost:9990" -ForegroundColor Yellow
Write-Host "Backend API: http://localhost:$BackendPort" -ForegroundColor Yellow
Write-Host "Frontend:    http://localhost:$FrontendPort" -ForegroundColor Yellow
Write-Host ""
Write-Host "Todos os componentes estao iniciando. Acompanhe as novas janelas abertas." -ForegroundColor Green
