# MySQL Configuration for Hospital Management System

## Prerequisites
1. Install MySQL Server
2. Create a database named `hospital_management`
3. Create a MySQL user with appropriate privileges

## Step 1: Create MySQL Database
```sql
CREATE DATABASE hospital_management;
CREATE USER 'hospital_user'@'localhost' IDENTIFIED BY 'hospital_password';
GRANT ALL PRIVILEGES ON hospital_management.* TO 'hospital_user'@'localhost';
FLUSH PRIVILEGES;
```

## Step 2: Update application.properties
Replace H2 configuration with MySQL configuration:

```properties
# MySQL Database Configuration
spring.datasource.url=jdbc:mysql://localhost:3306/hospital_management?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=hospital_user
spring.datasource.password=hospital_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate properties
spring.jpa.hibernate.ddl-auto=update
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

# Remove H2 console properties
# spring.h2.console.enabled=true
# spring.h2.console.path=/h2-console
```

## Step 3: Add MySQL Dependency (if not already present)
The MySQL connector should already be in your pom.xml:
```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>
```

## Step 4: Restart the Application
After updating configuration, restart your Spring Boot application.
The tables will be automatically created when the application starts.

## Step 5: Insert Sample Data
Use the same SQL from sample-data.sql file, but execute it in MySQL:

```bash
# Connect to MySQL
mysql -u hospital_user -p hospital_management

# Run the SQL commands from sample-data.sql
```

## Step 6: Access MySQL Data
You can use:
- MySQL Workbench
- phpMyAdmin
- Command line: `mysql -u hospital_user -p hospital_management`
- Any MySQL client tool
