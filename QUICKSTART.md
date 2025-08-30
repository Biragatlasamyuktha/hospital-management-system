# Hospital Management System - Quick Start Guide

## Overview
This is a comprehensive Hospital Management System built with:
- **Backend**: Spring Boot 3.2.0 with Java 17
- **Frontend**: Angular 15 with Bootstrap 5
- **Database**: H2 (in-memory for development)

## Prerequisites
Before running the application, ensure you have:

1. **Java 17 or higher** - [Download from Oracle](https://www.oracle.com/java/technologies/javase/jdk17-archive-downloads.html)
2. **Maven 3.6 or higher** - [Download from Apache](https://maven.apache.org/download.cgi)
3. **Node.js 18 or higher** - [Download from nodejs.org](https://nodejs.org/)

## Quick Start

### Option 1: Automatic Setup (Recommended)
Run the setup script for your platform:

**Windows:**
```bash
setup.bat
```

**Linux/Mac:**
```bash
chmod +x setup.sh
./setup.sh
```

### Option 2: Manual Setup

#### Backend Setup
1. Navigate to backend directory:
   ```bash
   cd backend
   ```

2. Build and run:
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

   The backend will be available at: http://localhost:8080

#### Frontend Setup
1. Navigate to frontend directory:
   ```bash
   cd frontend
   ```

2. Install dependencies and start:
   ```bash
   npm install
   npm start
   ```

   The frontend will be available at: http://localhost:4200

## Current Features

### ✅ Implemented Features
- **Dashboard**: Real-time hospital statistics and overview
- **Patient Management**: Complete CRUD operations
  - Add new patients with comprehensive information
  - View all patients with search functionality
  - Edit existing patient records
  - Delete patient records
- **Responsive Design**: Works on desktop, tablet, and mobile
- **REST API**: Full backend API with proper HTTP methods
- **Database**: H2 in-memory database with sample data

### 🚧 Under Development
- **Appointment Management**: Schedule and manage appointments
- **Staff Management**: Manage doctors, nurses, and administrative staff
- **Authentication**: User login and role-based access control

## Application Structure

### Backend (Spring Boot)
```
backend/
├── src/main/java/com/hospital/
│   ├── controller/          # REST API endpoints
│   ├── entity/             # JPA entities (User, Patient, Appointment)
│   ├── repository/         # Data access layer
│   ├── service/           # Business logic layer
│   └── config/            # Security and CORS configuration
├── src/main/resources/
│   └── application.properties  # Database and app configuration
└── pom.xml                # Maven dependencies
```

### Frontend (Angular)
```
frontend/
├── src/app/
│   ├── components/        # Angular components
│   │   ├── dashboard/     # Dashboard component
│   │   ├── patient/       # Patient management
│   │   └── shared/        # Reusable components
│   ├── models/           # TypeScript interfaces
│   ├── services/         # HTTP services for API calls
│   └── app-routing.module.ts  # Navigation routes
└── src/styles.css        # Global styles
```

## API Endpoints

### Patients API
- `GET /api/patients` - Get all patients
- `POST /api/patients` - Create new patient
- `GET /api/patients/{id}` - Get patient by ID
- `PUT /api/patients/{id}` - Update patient
- `DELETE /api/patients/{id}` - Delete patient
- `GET /api/patients/search?query=name` - Search patients

### Users API
- `GET /api/users` - Get all users
- `GET /api/users/doctors` - Get all doctors
- `POST /api/users` - Create new user

### Appointments API
- `GET /api/appointments` - Get all appointments
- `POST /api/appointments` - Create new appointment
- (More endpoints available but UI not yet implemented)

## Database Access

During development, you can access the H2 database console:
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

## Navigation

The application includes a sidebar navigation with the following sections:
- **Dashboard**: Overview and statistics
- **Patients**: Patient management (fully functional)
- **Appointments**: Appointment management (under development)
- **Staff**: Staff management (under development)

## Technology Stack Details

### Backend Dependencies
- Spring Boot Starter Web
- Spring Boot Starter Data JPA
- Spring Boot Starter Security
- Spring Boot Starter Validation
- H2 Database
- MySQL Connector (for production)
- JWT (for future authentication)

### Frontend Dependencies
- Angular Core & Router
- Bootstrap 5 (CSS framework)
- Font Awesome (icons)
- RxJS (reactive programming)

## Troubleshooting

### Common Issues

1. **Maven not found**:
   - Install Maven and add to system PATH
   - Alternative: Use Maven wrapper (./mvnw on Linux/Mac, mvnw.cmd on Windows)

2. **Node.js/npm not found**:
   - Install Node.js from nodejs.org
   - Restart terminal after installation

3. **Port conflicts**:
   - Backend uses port 8080
   - Frontend uses port 4200
   - Ensure these ports are available

4. **CORS errors**:
   - The backend is configured to allow requests from localhost:4200
   - If you change the frontend port, update CORS configuration

### Getting Help

If you encounter issues:
1. Check the terminal/console for error messages
2. Ensure all prerequisites are installed
3. Try restarting both applications
4. Check that ports 8080 and 4200 are available

## Future Enhancements

The application is designed to be extensible. Planned features include:
- Complete appointment management system
- User authentication and authorization
- Medical records and prescriptions
- Billing and payment integration
- Reporting and analytics
- Email notifications
- File upload for patient documents

## Development

To contribute to this project:
1. Fork the repository
2. Create feature branches for new functionality
3. Follow the established code structure
4. Test thoroughly before submitting pull requests

## License
This project is open source and available under the MIT License.
