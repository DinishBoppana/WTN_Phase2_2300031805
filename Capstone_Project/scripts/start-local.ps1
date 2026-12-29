# Starts the University Placement Management System backend services locally (requires MySQL running on 3306)
param(
    [string]$DbUser = "root",
    [string]$DbPassword = "root",
    [string]$KafkaBootstrap = "localhost:9092",
    [switch]$DisableKafka
)

$ErrorActionPreference = "Stop"
$root = Split-Path -Parent $PSScriptRoot
$backend = Join-Path $root "backend"
$java = "java"

if ($env:JAVA_HOME) {
    $java = Join-Path $env:JAVA_HOME "bin\java.exe"
}

$services = @(
    @{ Name = "service-discovery"; Port = 8761 },
    @{ Name = "auth-service"; Port = 8081 },
    @{ Name = "user-service"; Port = 8082 },
    @{ Name = "student-service"; Port = 8083 },
    @{ Name = "company-service"; Port = 8084 },
    @{ Name = "placement-service"; Port = 8085 },
    @{ Name = "eligibility-service"; Port = 8086 },
    @{ Name = "application-service"; Port = 8087 },
    @{ Name = "notification-service"; Port = 8088 },
    @{ Name = "core-business-service"; Port = 8089 },
    @{ Name = "booking-service"; Port = 8090 },
    @{ Name = "payment-service"; Port = 8091 },
    @{ Name = "api-gateway"; Port = 8080 }
)

$logDir = Join-Path $root "logs"
New-Item -ItemType Directory -Force -Path $logDir | Out-Null

$env:DB_USERNAME = $DbUser
$env:DB_PASSWORD = $DbPassword
$env:KAFKA_BOOTSTRAP_SERVERS = $KafkaBootstrap
if ($DisableKafka) { $env:KAFKA_ENABLED = "false" }

foreach ($svc in $services) {
    $jar = Join-Path $backend "$($svc.Name)\target\$($svc.Name)-1.0.0.jar"
    if (-not (Test-Path $jar)) {
        Write-Host "Missing JAR for $($svc.Name). Run 'mvn package -DskipTests' inside backend/ first." -ForegroundColor Yellow
        exit 1
    }
    $outLog = Join-Path $logDir "$($svc.Name).out.log"
    $errLog = Join-Path $logDir "$($svc.Name).err.log"
    Write-Host "Starting $($svc.Name) on port $($svc.Port)..." -ForegroundColor Cyan
    Start-Process -FilePath $java -ArgumentList "-Xmx256m", "-jar", "`"$jar`"" `
        -RedirectStandardOutput $outLog -RedirectStandardError $errLog -WindowStyle Hidden
    if ($svc.Name -eq "service-discovery") {
        Write-Host "Waiting 12s for Eureka Server..."
        Start-Sleep -Seconds 12
    } else {
        Start-Sleep -Seconds 2
    }
}

Write-Host "`nAll University Placement Management System services launched." -ForegroundColor Green
Write-Host "Eureka Dashboard : http://localhost:8761"
Write-Host "API Gateway      : http://localhost:8080/api/v1"
Write-Host "Frontend (run 'npm run dev' in frontend/) : http://localhost:5173"
