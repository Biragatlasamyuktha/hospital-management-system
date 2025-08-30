# Hospital Management System - API Test Script
Write-Host "Testing Hospital Management System APIs with Kafka Notifications" -ForegroundColor Green

$baseUrl = "http://localhost:8080/api"

# Test basic notification
Write-Host "`n1. Testing basic notification..." -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/notifications/test" -Method POST -Body "email=test@hospital.com&message=Test notification from PowerShell" -ContentType "application/x-www-form-urlencoded"
    Write-Host "✅ Test notification: $($response.Content)" -ForegroundColor Green
} catch {
    Write-Host "❌ Test notification failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test appointment reminder
Write-Host "`n2. Testing appointment reminder..." -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/notifications/appointment-reminder" -Method POST -Body "patientEmail=patient@test.com&doctorName=Dr. Smith&appointmentDate=2025-09-01 10:00" -ContentType "application/x-www-form-urlencoded"
    Write-Host "✅ Appointment reminder: $($response.Content)" -ForegroundColor Green
} catch {
    Write-Host "❌ Appointment reminder failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test system alert
Write-Host "`n3. Testing system alert..." -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/notifications/system-alert" -Method POST -Body "recipient=admin@hospital.com&message=System maintenance scheduled" -ContentType "application/x-www-form-urlencoded"
    Write-Host "✅ System alert: $($response.Content)" -ForegroundColor Green
} catch {
    Write-Host "❌ System alert failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test patient creation (with automatic notification)
Write-Host "`n4. Testing patient creation with notification..." -ForegroundColor Cyan
$patientData = @{
    firstName = "John"
    lastName = "Doe"
    dateOfBirth = "1990-01-15"
    gender = "MALE"
    phone = "+1234567890"
    email = "john.doe@test.com"
    address = "123 Main Street"
    bloodGroup = "A+"
    allergies = "None"
    medicalHistory = "Healthy"
    emergencyContactName = "Jane Doe"
    emergencyContact = "+1234567891"
} | ConvertTo-Json

try {
    $response = Invoke-WebRequest -Uri "$baseUrl/patients" -Method POST -Body $patientData -ContentType "application/json"
    Write-Host "✅ Patient created: $($response.Content)" -ForegroundColor Green
} catch {
    Write-Host "❌ Patient creation failed: $($_.Exception.Message)" -ForegroundColor Red
}

# Test broadcast message
Write-Host "`n5. Testing broadcast message..." -ForegroundColor Cyan
try {
    $response = Invoke-WebRequest -Uri "$baseUrl/notifications/broadcast" -Method POST -Body "title=Test Broadcast&message=This is a test broadcast message&recipients=user1@test.com,user2@test.com" -ContentType "application/x-www-form-urlencoded"
    Write-Host "✅ Broadcast message: $($response.Content)" -ForegroundColor Green
} catch {
    Write-Host "❌ Broadcast message failed: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host "`n📊 Check Kafka UI at http://localhost:8081 to see the messages!" -ForegroundColor Yellow
Write-Host "💌 Check application logs to see email notifications!" -ForegroundColor Yellow

Write-Host "`nTesting completed!" -ForegroundColor Green
