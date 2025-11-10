param(
    [switch]$IncludeDatabase
)

$scriptDir = Split-Path -Path $PSCommandPath -Parent
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $scriptDir ".."))
$wildflyVersion = "31.0.0.Final"
$wildflyDir = Join-Path $repoRoot "wildfly-$wildflyVersion"

function Get-ProcessesByPatterns {
    param(
        [string[]]$Patterns,
        [string]$ProcessName
    )

    $query = "Select * from Win32_Process"
    if ($ProcessName) {
        $query += " Where Name='$ProcessName'"
    }

    Get-CimInstance -Query $query | Where-Object {
        $cmd = $_.CommandLine
        if (-not $cmd) { return $false }
        foreach ($pattern in $Patterns) {
            if ($cmd -match $pattern) { return $true }
        }
        return $false
    }
}

function Stop-ProcessList {
    param(
        [string]$Description,
        [CimInstance[]]$Processes
    )

    if (-not $Processes -or $Processes.Count -eq 0) {
        Write-Host "Nenhum processo de $Description encontrado." -ForegroundColor Yellow
        return
    }

    $ids = $Processes | Select-Object -ExpandProperty ProcessId -Unique
    foreach ($id in $ids) {
        try {
            Stop-Process -Id $id -Force -ErrorAction Stop
            Write-Host "Processo $Description (PID $id) finalizado." -ForegroundColor Green
        } catch {
            Write-Host "Nao foi possivel encerrar PID $id ($Description): $_" -ForegroundColor Red
        }
    }
}

Write-Host "=========================================" -ForegroundColor Cyan
Write-Host "   Encerrando componentes do sistema     " -ForegroundColor Cyan
Write-Host "=========================================" -ForegroundColor Cyan
Write-Host ""

$frontendProcesses = Get-ProcessesByPatterns -ProcessName "node.exe" -Patterns @("ng serve", "webpack-dev-server", "localhost:420")
Stop-ProcessList -Description "frontend Angular" -Processes $frontendProcesses

$backendProcesses = @()
$backendProcesses += Get-ProcessesByPatterns -ProcessName "java.exe" -Patterns @("backend-module", "BackendApplication")
$backendProcesses += Get-ProcessesByPatterns -ProcessName "mvn.exe" -Patterns @("spring-boot:run", "backend-module")
$backendProcesses = $backendProcesses | Sort-Object ProcessId -Unique
Stop-ProcessList -Description "backend Spring Boot" -Processes $backendProcesses

if (Test-Path $wildflyDir) {
    $cli = Join-Path $wildflyDir "bin\jboss-cli.bat"
    if (Test-Path $cli) {
        Write-Host "Solicitando shutdown do WildFly..." -ForegroundColor Yellow
        try {
            & $cli --connect command=:shutdown --timeout=5
            Start-Sleep -Seconds 5
        } catch {
            Write-Host "Nao foi possivel executar shutdown via CLI: $_" -ForegroundColor Red
        }
    }

    $wildflyProcesses = Get-ProcessesByPatterns -ProcessName "java.exe" -Patterns @("wildfly-$wildflyVersion", "org.jboss.as.standalone")
    Stop-ProcessList -Description "WildFly" -Processes $wildflyProcesses
} else {
    Write-Host "WildFly nao encontrado no repositorio (diretorio wildfly-$wildflyVersion)." -ForegroundColor Yellow
}

if ($IncludeDatabase) {
    Write-Host "\nEncerrando PostgreSQL (Docker Compose)..." -ForegroundColor Cyan
    & (Join-Path $scriptDir "stop-database.ps1")
}

Write-Host "\nEncerramento concluido." -ForegroundColor Green

