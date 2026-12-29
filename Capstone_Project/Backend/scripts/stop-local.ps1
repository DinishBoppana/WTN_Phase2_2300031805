# Stops local Java microservices launched for University Placement Management System
Get-CimInstance Win32_Process -Filter "Name = 'java.exe'" |
    Where-Object { $_.CommandLine -like "*University-Placement-Management-System*" -or $_.CommandLine -like "*upms*" -or $_.CommandLine -like "*service-discovery-1.0.0.jar*" } |
    ForEach-Object {
        Write-Host "Stopping PID $($_.ProcessId): $($_.CommandLine)" -ForegroundColor Yellow
        Stop-Process -Id $_.ProcessId -Force
    }
Write-Host "Done." -ForegroundColor Green
