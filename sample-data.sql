-- Sample data for Hospital Management System
-- Run these queries in H2 Console or MySQL

-- Insert Users (Doctors, Admins, etc.)
INSERT INTO users (username, email, password, first_name, last_name, phone, role, created_at, updated_at) VALUES
('admin', 'admin@hospital.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'John', 'Admin', '+1234567890', 'ADMIN', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('dr.smith', 'dr.smith@hospital.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Alice', 'Smith', '+1234567891', 'DOCTOR', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('dr.johnson', 'dr.johnson@hospital.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Robert', 'Johnson', '+1234567892', 'DOCTOR', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('nurse.mary', 'nurse.mary@hospital.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Mary', 'Wilson', '+1234567893', 'NURSE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert Patients
INSERT INTO patients (first_name, last_name, date_of_birth, gender, phone, email, address, blood_group, allergies, medical_history, emergency_contact_name, emergency_contact, created_at, updated_at) VALUES
('Emma', 'Brown', '1985-03-15', 'FEMALE', '+1234567894', 'emma.brown@email.com', '123 Main St, City, State 12345', 'A+', 'Peanuts, Shellfish', 'Diabetes, Hypertension', 'David Brown', '+1234567895', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Michael', 'Davis', '1990-07-22', 'MALE', '+1234567896', 'michael.davis@email.com', '456 Oak Ave, City, State 12346', 'O-', 'None', 'Asthma', 'Sarah Davis', '+1234567897', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('Sarah', 'Miller', '1978-12-08', 'FEMALE', '+1234567898', 'sarah.miller@email.com', '789 Pine Rd, City, State 12347', 'B+', 'Latex', 'None', 'John Miller', '+1234567899', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
('James', 'Wilson', '1965-05-30', 'MALE', '+1234567800', 'james.wilson@email.com', '321 Elm St, City, State 12348', 'AB+', 'Penicillin', 'Heart Disease, Arthritis', 'Linda Wilson', '+1234567801', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Insert Appointments (using IDs from above users and patients)
INSERT INTO appointments (patient_id, doctor_id, appointment_date, reason, status, notes, created_at, updated_at) VALUES
(1, 2, '2025-09-01 09:00:00', 'Regular Checkup', 'SCHEDULED', 'Annual physical examination', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 2, '2025-09-01 10:30:00', 'Asthma Follow-up', 'CONFIRMED', 'Review inhaler usage and lung function', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 3, '2025-09-02 14:00:00', 'Consultation', 'SCHEDULED', 'Initial consultation for joint pain', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 3, '2025-09-02 15:30:00', 'Cardiology Follow-up', 'CONFIRMED', 'Monitor heart condition and medications', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(1, 2, '2025-09-03 11:00:00', 'Diabetes Management', 'SCHEDULED', 'Review blood sugar levels and diet plan', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

-- Query to verify data
-- SELECT * FROM users;
-- SELECT * FROM patients;
-- SELECT * FROM appointments;

-- Query to see appointments with patient and doctor names
-- SELECT 
--     a.id,
--     p.first_name AS patient_first_name,
--     p.last_name AS patient_last_name,
--     u.first_name AS doctor_first_name,
--     u.last_name AS doctor_last_name,
--     a.appointment_date,
--     a.reason,
--     a.status
-- FROM appointments a
-- JOIN patients p ON a.patient_id = p.id
-- JOIN users u ON a.doctor_id = u.id
-- ORDER BY a.appointment_date;
