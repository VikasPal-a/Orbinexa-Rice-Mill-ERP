$p = Get-NetTCPConnection -LocalPort 8080 -ErrorAction SilentlyContinue | Select-Object -ExpandProperty OwningProcess -Unique
if ($p) {
    Write-Host "Freeing port 8080 (stopping process $p)..." -ForegroundColor Yellow
    Stop-Process -Id $p -Force -ErrorAction SilentlyContinue
    Start-Sleep -Seconds 1
}
Write-Host "Starting Orbinexa Rice Mill ERP Backend..." -ForegroundColor Green
mvn spring-boot:run

