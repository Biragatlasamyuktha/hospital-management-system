# Hospital Management System Startup Script
Write-Host "Starting Hospital Management System Services..." -ForegroundColor Green

Write-Host "`nStarting Docker Services (Kafka, MySQL, Kafka UI)..." -ForegroundColor Yellow
docker-compose up -d

Write-Host "`nWaiting for services to be ready..." -ForegroundColor Yellow
Start-Sleep -Seconds 30

Write-Host "`nServices started successfully!" -ForegroundColor Green
Write-Host "`nAvailable Services:" -ForegroundColor Cyan
Write-Host "- Kafka: localhost:9092"
Write-Host "- Kafka UI: http://localhost:8081"
Write-Host "- MySQL: localhost:3306"

Write-Host "`nTo stop services, run: docker-compose down" -ForegroundColor Yellow

Write-Host "`nNow starting Spring Boot backend..." -ForegroundColor Green
Set-Location backend
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot"
.\mvnw.cmd spring-boot:run
