param(
    [switch]$Force
)

$scriptDir = Split-Path -Path $PSCommandPath -Parent
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $scriptDir ".."))
$originalDir = Get-Location

try {
    Set-Location $repoRoot

    $wildflyVersion = "31.0.0.Final"
    $wildflyDir = "wildfly-$wildflyVersion"
    $downloadUrl = "https://github.com/wildfly/wildfly/releases/download/$wildflyVersion/$wildflyDir.zip"

    Write-Host "=====================================" -ForegroundColor Cyan
    Write-Host "WildFly Setup" -ForegroundColor Cyan
    Write-Host "=====================================" -ForegroundColor Cyan
    Write-Host ""

    if (Test-Path $wildflyDir) {
        if (-not $Force) {
            Write-Host "WildFly ja existe em $wildflyDir" -ForegroundColor Yellow
            Write-Host "Use -Force para reinstalar." -ForegroundColor Yellow
            return
        }

        Write-Host "Removendo instalacao anterior..." -ForegroundColor Yellow
        Remove-Item -Recurse -Force $wildflyDir -ErrorAction SilentlyContinue
    }

    Write-Host "Baixando WildFly $wildflyVersion (pode levar alguns minutos)..." -ForegroundColor Green

    try {
        $ProgressPreference = 'SilentlyContinue'
        $zipPath = Join-Path $repoRoot "$wildflyDir.zip"

        $webClient = New-Object System.Net.WebClient
        Register-ObjectEvent -InputObject $webClient -EventName DownloadProgressChanged -SourceIdentifier WildFlyDownload -Action {
            Write-Progress -Activity "Baixando WildFly" -Status "{0}%" -PercentComplete $EventArgs.ProgressPercentage
        } | Out-Null
        $webClient.DownloadFile($downloadUrl, $zipPath)
        Unregister-Event WildFlyDownload -ErrorAction SilentlyContinue
        $webClient.Dispose()
        Write-Progress -Activity "Baixando WildFly" -Completed
        Write-Host "Download concluido!" -ForegroundColor Green
    } catch {
        Write-Host "Erro ao baixar WildFly: $_" -ForegroundColor Red
        Write-Host "Baixe manualmente de: $downloadUrl" -ForegroundColor Yellow
        throw
    }

    Write-Host "Extraindo WildFly..." -ForegroundColor Green
    try {
        Add-Type -AssemblyName System.IO.Compression.FileSystem -ErrorAction SilentlyContinue
        [System.IO.Compression.ZipFile]::ExtractToDirectory($zipPath, $repoRoot)
        Remove-Item $zipPath -Force
        Write-Host "Extracao concluida!" -ForegroundColor Green
    } catch {
        Write-Host "Falha na extracao padrao, tentando metodo alternativo..." -ForegroundColor Yellow
        Expand-Archive -Path $zipPath -DestinationPath $repoRoot -Force
        Remove-Item $zipPath -Force
        Write-Host "Extracao concluida (metodo alternativo)!" -ForegroundColor Green
    }

    Write-Host "Configurando usuario administrativo (admin/admin123)..." -ForegroundColor Cyan
    $addUserScript = Join-Path $wildflyDir "bin\add-user.bat"
    if (Test-Path $addUserScript) {
        & $addUserScript -u admin -p admin123 -s | Out-Null
    } else {
        Write-Host "Script add-user.bat nao encontrado!" -ForegroundColor Red
    }

    Write-Host ""
    Write-Host "WildFly instalado em: $(Join-Path $repoRoot $wildflyDir)" -ForegroundColor Green
    Write-Host "Console Admin: http://localhost:9990 (admin/admin123)" -ForegroundColor Yellow
    Write-Host ""
} finally {
    Set-Location $originalDir
}
