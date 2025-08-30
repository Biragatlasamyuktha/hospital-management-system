# Hospital Management System API Examples

## Base URL
http://localhost:8080/api

## 1. Create a New Patient
POST /api/patients
Content-Type: application/json

{
    "firstName": "John",
    "lastName": "Doe",
    "dateOfBirth": "1990-01-15",
    "gender": "MALE",
    "phone": "+1234567890",
    "email": "john.doe@email.com",
    "address": "123 Main Street, City, State 12345",
    "bloodGroup": "A+",
    "allergies": "None",
    "medicalHistory": "No significant history",
    "emergencyContactName": "Jane Doe",
    "emergencyContact": "+1234567891"
}

## 2. Create a New User (Doctor/Admin)
POST /api/users
Content-Type: application/json

{
    "username": "dr.brown",
    "email": "dr.brown@hospital.com",
    "password": "password123",
    "firstName": "Emily",
    "lastName": "Brown",
    "phone": "+1234567892",
    "role": "DOCTOR"
}

## 3. Create a New Appointment
POST /api/appointments
Content-Type: application/json

{
    "patientId": 1,
    "doctorId": 2,
    "appointmentDate": "2025-09-01T09:00:00",
    "reason": "Regular checkup",
    "status": "SCHEDULED",
    "notes": "Annual physical examination"
}

## 4. Get All Patients
GET /api/patients

## 5. Get All Users
GET /api/users

## 6. Get All Appointments
GET /api/appointments

## 7. Get Patient by ID
GET /api/patients/1

## 8. Update Patient
PUT /api/patients/1
Content-Type: application/json

{
    "firstName": "John",
    "lastName": "Doe",
    "dateOfBirth": "1990-01-15",
    "gender": "MALE",
    "phone": "+1234567890",
    "email": "john.updated@email.com",
    "address": "456 Updated Street, City, State 12345",
    "bloodGroup": "A+",
    "allergies": "Peanuts",
    "medicalHistory": "Updated medical history",
    "emergencyContactName": "Jane Doe",
    "emergencyContact": "+1234567891"
}

## 9. Delete Patient
DELETE /api/patients/1

## CURL Examples:

# Create a patient
curl -X POST http://localhost:8080/api/patients \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Alice",
    "lastName": "Johnson",
    "dateOfBirth": "1985-05-20",
    "gender": "FEMALE",
    "phone": "+1555123456",
    "email": "alice.johnson@email.com",
    "address": "789 Oak Avenue",
    "bloodGroup": "B+",
    "allergies": "None",
    "medicalHistory": "Healthy",
    "emergencyContactName": "Bob Johnson",
    "emergencyContact": "+1555123457"
  }'

# Get all patients
curl -X GET http://localhost:8080/api/patients
