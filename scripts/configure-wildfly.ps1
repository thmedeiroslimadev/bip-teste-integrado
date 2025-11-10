param(
    [string]$DbHost = "localhost",
    [int]$DbPort = 5432,
    [string]$DbName = "beneficios",
    [string]$DbUser = "postgres",
    [string]$DbPassword = "postgres",
    [string]$DriverVersion = "42.7.1"
)

$scriptDir = Split-Path -Path $PSCommandPath -Parent
$repoRoot = [System.IO.Path]::GetFullPath((Join-Path $scriptDir ".."))
$originalDir = Get-Location

try {
    Set-Location $repoRoot

    $wildflyVersion = "31.0.0.Final"
    $wildflyDir = Join-Path $repoRoot "wildfly-$wildflyVersion"
    if (-not (Test-Path $wildflyDir)) {
        Write-Host "WildFly nao encontrado em $wildflyDir" -ForegroundColor Red
        Write-Host "Execute primeiro: .\scripts\setup-wildfly.ps1" -ForegroundColor Yellow
        return
    }

    $modulesDir = Join-Path $wildflyDir "modules\system\layers\base\org\postgresql\main"
    if (-not (Test-Path $modulesDir)) {
        New-Item -ItemType Directory -Path $modulesDir -Force | Out-Null
    }

    $driverJarName = "postgresql-$DriverVersion.jar"
    $driverPath = Join-Path $modulesDir $driverJarName
    if (-not (Test-Path $driverPath)) {
        $driverUrl = "https://jdbc.postgresql.org/download/$driverJarName"
        Write-Host "Baixando driver JDBC ($driverUrl)..." -ForegroundColor Yellow
        try {
            Invoke-WebRequest -Uri $driverUrl -OutFile $driverPath -UseBasicParsing
            Write-Host "Driver baixado para $driverPath" -ForegroundColor Green
        } catch {
            Write-Host "Erro ao baixar driver JDBC: $_" -ForegroundColor Red
            throw
        }
    } else {
        Write-Host "Driver JDBC ja presente em $driverPath" -ForegroundColor Green
    }

    $moduleXml = Join-Path $modulesDir "module.xml"
    $moduleContent = @"
<?xml version="1.0" encoding="UTF-8"?>
<module xmlns="urn:jboss:module:1.9" name="org.postgresql">
    <resources>
        <resource-root path="$driverJarName"/>
    </resources>
    <dependencies>
        <module name="jakarta.api"/>
        <module name="jakarta.transaction.api"/>
    </dependencies>
</module>
"@
    Set-Content -Path $moduleXml -Value $moduleContent -Encoding UTF8
    Write-Host "module.xml atualizado" -ForegroundColor Green

    $cliScriptPath = Join-Path $env:TEMP ("configure-wildfly-" + [guid]::NewGuid().ToString() + ".cli")
    $connectionUrl = "jdbc:postgresql://$DbHost:$DbPort/$DbName"

    $cliContent = @"
connect

try
    /subsystem=datasources/data-source=BeneficiosDS:remove()
catch
end-try

try
    /subsystem=datasources/jdbc-driver=postgresql:remove()
catch
end-try

try
    module remove --name=org.postgresql
catch
end-try

module add --name=org.postgresql --resources="$driverPath" --dependencies=jakarta.api,jakarta.transaction.api
/subsystem=datasources/jdbc-driver=postgresql:add(driver-name=postgresql,driver-module-name=org.postgresql,driver-class-name=org.postgresql.Driver)
/subsystem=datasources/data-source=BeneficiosDS:add(connection-url=$connectionUrl,jndi-name=java:jboss/datasources/BeneficiosDS,enabled=true,user-name=$DbUser,password=$DbPassword,driver-name=postgresql)
/subsystem=datasources/data-source=BeneficiosDS:test-connection-in-pool

exit
"@
    Set-Content -Path $cliScriptPath -Value $cliContent -Encoding UTF8

    $jbossCli = Join-Path $wildflyDir "bin\jboss-cli.bat"
    if (-not (Test-Path $jbossCli)) {
        Write-Host "jboss-cli.bat nao encontrado!" -ForegroundColor Red
        Remove-Item $cliScriptPath -Force
        return
    }

    Write-Host "Executando configuracao via jboss-cli..." -ForegroundColor Yellow
    & $jbossCli "--file=$cliScriptPath" | Write-Host
    if ($LASTEXITCODE -ne 0) {
        throw "Falha ao executar jboss-cli. Certifique-se de que o WildFly esta em execucao."
    }

    Write-Host "DataSource configurado com sucesso!" -ForegroundColor Green
    Write-Host "JNDI: java:jboss/datasources/BeneficiosDS" -ForegroundColor Cyan
} finally {
    if (Test-Path $cliScriptPath) {
        Remove-Item $cliScriptPath -Force
    }
    Set-Location $originalDir
}
