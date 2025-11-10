param(
    [string]$JavaHome
)

$scriptDir = Split-Path -Path $PSCommandPath -Parent
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $scriptDir ".."))
$wildflyVersion = "31.0.0.Final"
$wildflyDir = Join-Path $repoRoot "wildfly-$wildflyVersion"
$wildflyBin = Join-Path $wildflyDir "bin"
$standaloneScript = Join-Path $wildflyBin "standalone.bat"

function Get-JavaMajor {
    param([string]$JavaHomePath)

    $javaExe = Join-Path $JavaHomePath "bin\java.exe"
    if (-not (Test-Path $javaExe)) { return $null }

    $output = & $javaExe -version 2>&1
    if ($LASTEXITCODE -ne 0) { return $null }

    $firstLine = $output | Select-Object -First 1
    if ($firstLine -match '"(?<version>[^\"]+)"') {
        $version = $Matches['version']
        $parts = $version.Split('.')
        $majorCandidate = $parts[0]
        if ($majorCandidate -eq '1' -and $parts.Length -ge 2) {
            $majorCandidate = $parts[1]
        }
        [int]$majorValue = 0
        if ([int]::TryParse($majorCandidate, [ref]$majorValue)) {
            return $majorValue
        }
    }
    return $null
}

function Resolve-JavaHome {
    param([string[]]$Candidates)

    foreach ($candidate in ($Candidates | Where-Object { $_ } | Select-Object -Unique)) {
        if (-not (Test-Path $candidate)) { continue }
        $fullPath = [System.IO.Path]::GetFullPath($candidate)
        $major = Get-JavaMajor -JavaHomePath $fullPath
        if ($major -ge 17) {
            return [pscustomobject]@{ Path = $fullPath; Major = $major }
        }
    }
    return $null
}

if (-not (Test-Path $wildflyDir)) {
    Write-Host "WildFly nao encontrado. Execute .\\scripts\\setup-wildfly.ps1" -ForegroundColor Red
    exit 1
}

if (-not (Test-Path $standaloneScript)) {
    Write-Host "Arquivo standalone.bat nao encontrado em $standaloneScript" -ForegroundColor Red
    exit 1
}

$candidateList = @()
if ($JavaHome) { $candidateList += $JavaHome }
if ($env:JAVA_HOME) { $candidateList += $env:JAVA_HOME }

$searchRoots = @()
$searchRoots += (Join-Path $repoRoot "java")
$searchRoots += (Join-Path $env:USERPROFILE "java")
$searchRoots += (Join-Path $env:USERPROFILE ".jdks")
$programFiles = [Environment]::GetEnvironmentVariable("ProgramFiles")
if ($programFiles) { $searchRoots += (Join-Path $programFiles "Java") }
$programFilesx86 = [Environment]::GetEnvironmentVariable("ProgramFiles(x86)")
if ($programFilesx86) { $searchRoots += (Join-Path $programFilesx86 "Java") }

foreach ($root in $searchRoots | Where-Object { $_ -and (Test-Path $_) }) {
    try {
        Get-ChildItem -Path $root -Directory -Filter "jdk*" -ErrorAction SilentlyContinue | ForEach-Object {
            $candidateList += $_.FullName
        }
    } catch {}
}

$resolvedJava = Resolve-JavaHome -Candidates $candidateList
if (-not $resolvedJava) {
    Write-Host "Nao foi possivel localizar um JDK 17+. Informe o caminho com -JavaHome ou configure JAVA_HOME." -ForegroundColor Red
    exit 1
}

$javaHomeToUse = $resolvedJava.Path
$javaMajor = $resolvedJava.Major

$previousJavaHome = $env:JAVA_HOME
$previousPath = $env:PATH

$env:JAVA_HOME = $javaHomeToUse
$env:PATH = (Join-Path $javaHomeToUse "bin") + ";" + $previousPath

Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "Iniciando WildFly (modo standalone)" -ForegroundColor Cyan
Write-Host "=====================================" -ForegroundColor Cyan
Write-Host "Console Admin: http://localhost:9990" -ForegroundColor Yellow
Write-Host "Aplicacoes:  http://localhost:8080" -ForegroundColor Yellow
Write-Host "Pressione CTRL+C para encerrar" -ForegroundColor Gray
Write-Host "JAVA_HOME: $javaHomeToUse (Java $javaMajor)" -ForegroundColor Yellow
Write-Host ""

$originalDir = Get-Location
try {
    Set-Location $wildflyBin
    & cmd /c "standalone.bat"
} finally {
    if ($previousJavaHome) {
        $env:JAVA_HOME = $previousJavaHome
    } else {
        Remove-Item Env:JAVA_HOME -ErrorAction SilentlyContinue
    }

    if ($previousPath) {
        $env:PATH = $previousPath
    }

    Set-Location $originalDir
}
