# Hospital Management System - Kafka Notification Service

This system includes a comprehensive notification service using Apache Kafka for real-time messaging and notifications.

## 🚀 Quick Start

### 1. Start Kafka and MySQL Services

```bash
# From the project root directory
docker-compose up -d
```

This will start:
- **Zookeeper** (port 2181)
- **Kafka** (port 9092) 
- **Kafka UI** (port 8081) - Web interface for Kafka
- **MySQL** (port 3306)

### 2. Start the Backend Application

```bash
cd backend
# Windows
$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-21.0.8.9-hotspot"
.\mvnw.cmd spring-boot:run

# Linux/Mac
export JAVA_HOME=/path/to/java
./mvnw spring-boot:run
```

## 📊 Kafka Topics

The system automatically creates these topics:

- `appointment-notifications` - Appointment-related notifications
- `patient-notifications` - Patient registration/updates  
- `user-notifications` - User management and system alerts

## 🔔 Notification Types

### Appointment Notifications
- **APPOINTMENT_CREATED** - New appointment scheduled
- **APPOINTMENT_UPDATED** - Appointment details changed
- **APPOINTMENT_CANCELLED** - Appointment cancelled
- **APPOINTMENT_REMINDER** - Reminder before appointment

### Patient Notifications  
- **PATIENT_REGISTERED** - Welcome message for new patients
- **PATIENT_UPDATED** - Profile update confirmations

### User Notifications
- **USER_CREATED** - New user account created
- **USER_UPDATED** - User profile updated
- **SYSTEM_ALERT** - Important system messages

## 🛠️ Testing the Notification System

### 1. Monitor Kafka Messages

Visit **Kafka UI**: http://localhost:8081
- View topics and messages
- Monitor consumer groups
- Debug message flow

### 2. Test API Endpoints

#### Test Basic Notification
```bash
POST http://localhost:8080/api/notifications/test
Content-Type: application/x-www-form-urlencoded

email=patient@hospital.com&message=This is a test notification
```

#### Send Appointment Reminder
```bash
POST http://localhost:8080/api/notifications/appointment-reminder
Content-Type: application/x-www-form-urlencoded

patientEmail=patient@example.com&doctorName=Dr. Smith&appointmentDate=2025-09-01 10:00
```

#### Send System Alert
```bash
POST http://localhost:8080/api/notifications/system-alert
Content-Type: application/x-www-form-urlencoded

recipient=admin@hospital.com&message=System maintenance scheduled for tonight
```

#### Broadcast Message
```bash
POST http://localhost:8080/api/notifications/broadcast
Content-Type: application/x-www-form-urlencoded

title=Important Update&message=New features available&recipients=user1@test.com,user2@test.com,user3@test.com
```

### 3. Test Automatic Notifications

#### Create a Patient (triggers welcome notification)
```bash
POST http://localhost:8080/api/patients
Content-Type: application/json

{
    "firstName": "John",
    "lastName": "Doe",
    "dateOfBirth": "1990-01-15",
    "gender": "MALE",
    "phone": "+1234567890",
    "email": "john.doe@example.com",
    "address": "123 Main Street",
    "bloodGroup": "A+",
    "allergies": "None",
    "medicalHistory": "Healthy",
    "emergencyContactName": "Jane Doe",
    "emergencyContact": "+1234567891"
}
```

#### Create an Appointment (triggers appointment notification)
```bash
POST http://localhost:8080/api/appointments
Content-Type: application/json

{
    "patient": {"id": 1},
    "doctor": {"id": 1}, 
    "appointmentDate": "2025-09-01T10:00:00",
    "reason": "Regular Checkup",
    "status": "SCHEDULED"
}
```

## 📱 Notification Channels

Currently implemented:
- **Email Notifications** - Console logging (easily extendable to real email)
- **Kafka Messages** - For real-time processing and integration

### Extending to Other Channels

The system is designed to easily add:
- **SMS Notifications**
- **Push Notifications** 
- **Slack/Teams Integration**
- **WhatsApp Business API**

## ⚙️ Configuration

### Application Configuration (`config.properties`)

```properties
# Kafka Configuration
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.consumer.group-id=hospital-management-group
spring.kafka.consumer.auto-offset-reset=earliest

# Kafka Topics
kafka.topics.appointment-notifications=appointment-notifications
kafka.topics.patient-notifications=patient-notifications  
kafka.topics.user-notifications=user-notifications
```

### Docker Services

```yaml
# Kafka accessible at localhost:9092
# Kafka UI at localhost:8081
# MySQL at localhost:3306
```

## 🏗️ Architecture

```
Hospital Management System
├── REST API Controllers
├── Business Services  
├── Notification Service ──── Kafka Producer
├── Kafka Topics
├── Notification Consumer ──── Email Service
└── External Integrations
```

## 🔍 Monitoring

### 1. Application Logs
```bash
# View notification logs
tail -f logs/application.log | grep "NotificationService\|NotificationConsumer"
```

### 2. Kafka UI Dashboard
- **Topics**: Monitor message volume and partitions
- **Consumers**: Check consumer lag and processing
- **Messages**: View message content and headers

### 3. Message Flow
1. **Business Action** (create appointment, register patient)
2. **Service Layer** calls NotificationService
3. **Producer** sends message to Kafka topic
4. **Consumer** processes message
5. **Email/SMS/Push** notification sent

## 🛡️ Production Considerations

### Security
- Add authentication/authorization for notification endpoints
- Encrypt sensitive data in messages
- Use SSL/TLS for Kafka connections

### Scalability  
- Multiple Kafka partitions for high throughput
- Multiple consumer instances for parallel processing
- Dead letter queues for failed messages

### Reliability
- Message persistence in Kafka
- Retry mechanisms for failed notifications
- Monitoring and alerting for system health

## 🔧 Troubleshooting

### Kafka Connection Issues
```bash
# Check if Kafka is running
docker ps | grep kafka

# View Kafka logs
docker logs kafka

# Test Kafka connection
docker exec -it kafka kafka-topics --bootstrap-server localhost:9092 --list
```

### Missing Topics
Topics are auto-created when the application starts. If needed, create manually:

```bash
docker exec -it kafka kafka-topics --create --topic appointment-notifications --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
```

### Consumer Not Processing
- Check consumer group status in Kafka UI
- Verify message format and serialization
- Check application logs for consumer errors

## 🚀 Next Steps

1. **Add Real Email Integration** (SendGrid, AWS SES)
2. **Implement SMS Service** (Twilio, AWS SNS)  
3. **Add Push Notifications** (Firebase FCM)
4. **Create Notification Dashboard** (Angular UI)
5. **Add Notification Preferences** (User settings)
6. **Implement Message Templates**
7. **Add Notification History/Audit**

The notification system is now ready to handle real-time messaging for your hospital management system! 🏥✨
