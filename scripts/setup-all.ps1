param(
    [switch]$SkipDatabase,
    [switch]$SkipWildFly,
    [switch]$SkipBuild,
    [switch]$ReinstallWildFly
)

$ErrorActionPreference = "Stop"

$scriptDir = Split-Path -Path $PSCommandPath -Parent
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $scriptDir ".."))
$originalDir = Get-Location

try {
    Set-Location $repoRoot

    Write-Host "=========================================" -ForegroundColor Cyan
    Write-Host "     Setup Completo - BIP Integrado      " -ForegroundColor Cyan
    Write-Host "=========================================" -ForegroundColor Cyan

    Write-Host "\n[1/4] Verificando pre-requisitos..." -ForegroundColor Green

    $javaCmd = Get-Command java -ErrorAction SilentlyContinue
    if (-not $javaCmd) {
        throw "Java nao encontrado no PATH. Instale o JDK 17+ e configure o JAVA_HOME."
    }
    Write-Host "  Java: $((cmd /c java -version 2>&1)[0])" -ForegroundColor Gray

    $mavenCmd = Get-Command mvn -ErrorAction SilentlyContinue
    if (-not $mavenCmd) {
        throw "Maven nao encontrado no PATH. Instale o Maven 3.6+."
    }
    Write-Host "  Maven: $((mvn -version)[0])" -ForegroundColor Gray

    if (-not $SkipDatabase) {
        Write-Host "\n[2/4] Provisionando PostgreSQL (Docker Compose)..." -ForegroundColor Green
        & (Join-Path $scriptDir "setup-database-docker.ps1")
    } else {
        Write-Host "\n[2/4] Provisionamento do banco pulado." -ForegroundColor Yellow
    }

    if (-not $SkipWildFly) {
        Write-Host "\n[3/4] Instalando/atualizando WildFly..." -ForegroundColor Green
        $setupWildFly = Join-Path $scriptDir "setup-wildfly.ps1"
        if ($ReinstallWildFly) {
            & $setupWildFly -Force
        } elseif (-not (Test-Path (Join-Path $repoRoot "wildfly-31.0.0.Final"))) {
            & $setupWildFly
        } else {
            Write-Host "WildFly ja instalado. Use -ReinstallWildFly para reinstalar." -ForegroundColor Yellow
        }

        Write-Host "Configurando driver e datasource..." -ForegroundColor Green
        & (Join-Path $scriptDir "configure-wildfly.ps1")
    } else {
        Write-Host "\n[3/4] Configuracao do WildFly pulada." -ForegroundColor Yellow
    }

    if (-not $SkipBuild) {
        Write-Host "\n[4/4] Executando mvn clean install..." -ForegroundColor Green
        mvn clean install
    } else {
        Write-Host "\n[4/4] Build Maven pulado." -ForegroundColor Yellow
    }

    Write-Host "\nSetup concluido!" -ForegroundColor Green
    Write-Host "Proximos passos recomendados:" -ForegroundColor Cyan
    Write-Host "  1. Iniciar WildFly:    .\\scripts\\start-wildfly.ps1" -ForegroundColor White
    Write-Host "  2. Deploy do EJB:     .\\scripts\\deploy-ejb.ps1" -ForegroundColor White
    Write-Host "  3. Iniciar backend:    .\\scripts\\start-backend.ps1" -ForegroundColor White
    Write-Host "  4. Executar frontend:  cd frontend && npm start" -ForegroundColor White
} catch {
    Write-Host "Erro durante o setup: $_" -ForegroundColor Red
    throw
} finally {
    Set-Location $originalDir
}
