# Hospital Management System

A comprehensive Hospital Management System built with Angular frontend and Spring Boot backend.

## Project Structure

```
hospital-management-system/
├── backend/          # Spring Boot REST API
├── frontend/         # Angular Web Application
└── README.md
```

## Features

### Current Features (Implemented)
- **Dashboard**: Overview of hospital statistics
- **Patient Management**: CRUD operations for patient records
- **Responsive UI**: Modern, mobile-friendly interface
- **REST API**: Full backend API for all operations

### Features Under Development
- **Appointment Management**: Schedule and manage appointments
- **Staff Management**: Manage doctors, nurses, and staff
- **Authentication & Authorization**: Secure login system
- **Reporting**: Generate various reports
- **Medical Records**: Detailed patient medical history

## Technologies Used

### Backend
- **Spring Boot 3.2.0** - Main framework
- **Spring Data JPA** - Database operations
- **Spring Security** - Authentication & security
- **H2 Database** - In-memory database (for development)
- **MySQL** - Production database support
- **Maven** - Build tool

### Frontend
- **Angular 15** - Frontend framework
- **Bootstrap 5** - CSS framework
- **Font Awesome** - Icons
- **RxJS** - Reactive programming
- **TypeScript** - Programming language

## Getting Started

### Prerequisites
- Java 17 or higher
- Node.js 18 or higher
- Maven 3.6 or higher

### Running the Backend

1. Navigate to the backend directory:
   ```bash
   cd backend
   ```

2. Run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```

   The backend will start on `http://localhost:8080`

3. Access H2 Console (for database inspection):
   - URL: `http://localhost:8080/h2-console`
   - JDBC URL: `jdbc:h2:mem:testdb`
   - Username: `sa`
   - Password: `password`

### Running the Frontend

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies (if not already installed):
   ```bash
   npm install
   ```

3. Start the Angular development server:
   ```bash
   npm start
   ```

   The frontend will start on `http://localhost:4200`

## API Endpoints

### Patients
- `GET /api/patients` - Get all patients
- `GET /api/patients/{id}` - Get patient by ID
- `POST /api/patients` - Create new patient
- `PUT /api/patients/{id}` - Update patient
- `DELETE /api/patients/{id}` - Delete patient
- `GET /api/patients/search?query={query}` - Search patients

### Users
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users/doctors` - Get all doctors
- `POST /api/users` - Create new user
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### Appointments
- `GET /api/appointments` - Get all appointments
- `GET /api/appointments/{id}` - Get appointment by ID
- `POST /api/appointments` - Create new appointment
- `PUT /api/appointments/{id}` - Update appointment
- `DELETE /api/appointments/{id}` - Delete appointment
- `GET /api/appointments/patient/{patientId}` - Get patient appointments
- `GET /api/appointments/doctor/{doctorId}` - Get doctor appointments

## Database Schema

### Users
- User management for doctors, nurses, admin staff
- Role-based access control
- Password encryption

### Patients
- Complete patient demographic information
- Medical history and allergies
- Emergency contact information

### Appointments
- Doctor-patient appointment scheduling
- Status tracking (scheduled, confirmed, completed, etc.)
- Date and time management

## Development Status

✅ **Completed:**
- Basic project structure
- Patient management (full CRUD)
- Dashboard with statistics
- Responsive UI design
- REST API foundation
- Database schema design

🚧 **In Progress:**
- Appointment management system
- Staff/User management
- Authentication system

📋 **Planned:**
- Medical records management
- Prescription management
- Billing system
- Reports and analytics
- Email notifications
- Advanced search and filtering

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/new-feature`)
3. Commit your changes (`git commit -am 'Add some feature'`)
4. Push to the branch (`git push origin feature/new-feature`)
5. Create a new Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support or questions, please create an issue in the repository.
