$ErrorActionPreference = "Stop"

Write-Host "======================================" -ForegroundColor Cyan
Write-Host "  BIP - Stopping Services" -ForegroundColor Cyan
Write-Host "======================================" -ForegroundColor Cyan
Write-Host ""

docker-compose down

Write-Host ""
Write-Host "Services stopped successfully!" -ForegroundColor Green
Write-Host ""
Write-Host "To remove volumes: docker-compose down -v"
Write-Host "To start again: .\docker-up.ps1"

