param(
    [switch]$RemoveData
)

$scriptDir = Split-Path -Path $PSCommandPath -Parent
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $scriptDir ".."))
$composeFile = Join-Path $repoRoot "docker-compose.yml"

function Invoke-Compose {
    param([string[]]$ComposeArgs)

    $composeExe = Get-Command docker-compose -ErrorAction SilentlyContinue
    if ($composeExe) {
        & docker-compose @ComposeArgs
    } else {
        & docker @('compose') + $ComposeArgs
    }
}

if (-not (Test-Path $composeFile)) {
    Write-Host "docker-compose.yml nao encontrado em $composeFile" -ForegroundColor Red
    exit 1
}

if ($RemoveData) {
    Write-Host "Parando e removendo container + volume..." -ForegroundColor Yellow
    Invoke-Compose -ComposeArgs @('-f', $composeFile, 'down', '-v')
} else {
    Write-Host "Parando container (dados preservados)..." -ForegroundColor Yellow
    Invoke-Compose -ComposeArgs @('-f', $composeFile, 'down')
}

if ($LASTEXITCODE -eq 0) {
    Write-Host "Container finalizado." -ForegroundColor Green
} else {
    Write-Host "Docker Compose retornou codigo $LASTEXITCODE" -ForegroundColor Red
}
