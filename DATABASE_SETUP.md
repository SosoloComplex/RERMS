# RERMS Database Setup Guide

## MySQL Database Initialization

### Step 1: Create Database and User

```sql
-- Create database
CREATE DATABASE Rerms CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Create user
CREATE USER 'Rerms'@'localhost' IDENTIFIED BY 'Rerms123';

-- Grant privileges
GRANT ALL PRIVILEGES ON Rerms.* TO 'Rerms'@'localhost';

-- Apply changes
FLUSH PRIVILEGES;

-- Verify
SHOW DATABASES;
```

### Step 2: Connect to the Database

```bash
mysql -u Rerms -p
# Enter password: Rerms123
USE Rerms;
```

### Step 3: Initial Data (Optional)

After the application creates tables through Hibernate, you can add test data:

```sql
-- Insert test users
INSERT INTO users (first_name, last_name, email, phone_number, password, role, created_at, updated_at) VALUES
('John', 'Doe', 'john.doe@email.com', '0755123456', 'password123', 'TENANT', NOW(), NOW()),
('Jane', 'Smith', 'jane.smith@email.com', '0755234567', 'password123', 'LANDLORD', NOW(), NOW()),
('Admin', 'User', 'admin@email.com', '0755345678', 'admin123', 'ADMIN', NOW(), NOW());

-- Insert test properties
INSERT INTO properties (type, price, currency, description, available, created_at, updated_at, user_id)
VALUES
('APARTMENT', 500000, 'TZS', 'Beautiful 2BR apartment in Dar es Salaam', true, NOW(), NOW(), 2),
('HOUSE', 800000, 'TZS', 'Spacious 3BR house with garden', true, NOW(), NOW(), 2),
('FLAT', 300000, 'TZS', '1BR flat in city center', true, NOW(), NOW(), 2);
```

## Configuration Files

### Application Properties

Location: `src/main/resources/application.properties`

```properties
# Application
spring.application.name=RERMS

# Server
server.port=8080
server.servlet.context-path=/

# Database
spring.datasource.url=jdbc:mysql://localhost:3306/Rerms?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=Rerms
spring.datasource.password=Rerms123
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
spring.jpa.properties.hibernate.format_sql=true

# Logging
logging.level.root=INFO
logging.level.com.RERMS=DEBUG

# Error handling
server.error.include-message=always
server.error.include-binding-errors=always
server.error.include-stacktrace=always
```

## Build & Run Instructions

### Option 1: Using Maven Wrapper (Recommended)

```bash
# Navigate to project directory
cd RERMs

# Clean build
./mvnw clean

# Compile
./mvnw compile

# Run tests (if any)
./mvnw test

# Run application
./mvnw spring-boot:run
```

### Option 2: Using System Maven

```bash
cd RERMs
mvn clean spring-boot:run
```

### Option 3: Build JAR and Run

```bash
# Build JAR
./mvnw clean package

# Run JAR
java -jar target/RERMS-0.0.1-SNAPSHOT.jar
```

## Access the Application

Once the application starts, open your browser and navigate to:

```
http://localhost:8080
```

### Test Credentials

Use the following accounts to test different roles:

**Tenant:**
- Email: john.doe@email.com
- Password: password123

**Landlord:**
- Email: jane.smith@email.com
- Password: password123

**Admin:**
- Email: admin@email.com
- Password: admin123

## Troubleshooting

### "Connection refused" Error
```
Error: The TCP/IP connection to the host localhost, port 3306, failed. 
Command: CONNECT
Protocol Version: 10.2
Driver: MySQL Connector Java/8.0.x
```

**Solution:**
1. Ensure MySQL is running: `sudo service mysql start`
2. Verify database URL in `application.properties`
3. Check credentials

### "Access denied for user" Error
```
SQLException: Access denied for user 'Rerms'@'localhost'
```

**Solution:**
1. Verify MySQL user exists: `mysql -u root -p`
2. Check password in `application.properties`
3. Reset password if needed:
```sql
ALTER USER 'Rerms'@'localhost' IDENTIFIED BY 'Rerms123';
```

### "Database does not exist" Error
```
SQLException: Unknown database 'Rerms'
```

**Solution:**
1. Create database: `CREATE DATABASE Rerms;`
2. Verify with: `SHOW DATABASES;`
3. Make sure user has all privileges

### Port Already in Use
```
Address already in use: bind
```

**Solution:**
1. Change port in `application.properties`: `server.port=8081`
2. Or kill process using port 8080:
```bash
# Linux/Mac
lsof -i :8080
kill -9 <PID>

# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### Compilation Errors
```
[ERROR] Compilation failure
```

**Solution:**
1. Ensure Java 21 is installed: `java -version`
2. Clean build: `./mvnw clean compile`
3. Check for plugin conflicts in pom.xml

## Hibernate DDL Strategy

The `spring.jpa.hibernate.ddl-auto` setting controls database schema creation:

- `create` - Drop existing schema and create new (dangerous on production!)
- `create-drop` - Create on startup, drop on shutdown
- `update` - Update schema (recommended for development)
- `validate` - Validate schema matches entities
- `none` - Do nothing

**Current setting: `update`** - Safe for development, creates/updates tables as needed.

For production, use `validate` and manage migrations manually.

## Performance Optimization

### Database Indexes

```sql
-- Improve query performance
CREATE INDEX idx_user_email ON users(email);
CREATE INDEX idx_user_role ON users(role);
CREATE INDEX idx_property_user ON properties(user_id);
CREATE INDEX idx_booking_status ON bookings(status);
CREATE INDEX idx_payment_user ON payments(user_id);
```

### Connection Pool

Add to `application.properties` for better connection management:

```properties
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=20000
spring.datasource.hikari.idle-timeout=300000
```

## Backup & Recovery

### Backup Database
```bash
mysqldump -u Rerms -p Rerms > rerms_backup.sql
```

### Restore Database
```bash
mysql -u Rerms -p Rerms < rerms_backup.sql
```

## Monitoring

### Check Database Size
```sql
SELECT table_schema AS 'Database', 
       ROUND(SUM(data_length + index_length) / 1024 / 1024, 2) AS 'Size in MB'
FROM information_schema.TABLES
WHERE table_schema = 'Rerms'
GROUP BY table_schema;
```

### View Table Statistics
```sql
SELECT table_name, table_rows, round(((data_length + index_length) / 1024 / 1024), 2) as 'Size in MB'
FROM information_schema.TABLES
WHERE table_schema = 'Rerms'
ORDER BY table_rows DESC;
```

---

For additional help, consult:
- Spring Boot Documentation: https://spring.io/projects/spring-boot
- Spring Data JPA: https://spring.io/projects/spring-data-jpa
- MySQL Documentation: https://dev.mysql.com/doc/

