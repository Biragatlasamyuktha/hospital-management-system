@echo off
echo Starting Hospital Management System Services...
echo.

echo Starting Docker Services (Kafka, MySQL, Kafka UI)...
docker-compose up -d

echo.
echo Waiting for services to be ready...
timeout /t 30 /nobreak >nul

echo.
echo Services started successfully!
echo.
echo Available Services:
echo - Kafka: localhost:9092
echo - Kafka UI: http://localhost:8081
echo - MySQL: localhost:3306
echo.
echo To stop services, run: docker-compose down
echo.
echo Now starting Spring Boot backend...
cd backend
set JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot
mvnw.cmd spring-boot:run
