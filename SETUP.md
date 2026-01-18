# Setup Guide - Employee Management System

This guide provides detailed instructions for setting up and running the Employee Management System.

## Table of Contents
1. [Prerequisites](#prerequisites)
2. [Quick Start with Docker](#quick-start-with-docker)
3. [Local Development Setup](#local-development-setup)
4. [Configuration](#configuration)
5. [Testing the Application](#testing-the-application)
6. [Troubleshooting](#troubleshooting)

## Prerequisites

### Required Software
- **Docker Desktop** 20.10+ (Recommended for quick start)
  - Download: https://www.docker.com/products/docker-desktop
- **Java 17** or higher (For local development)
  - Download: https://adoptium.net/
- **Maven 3.6+** (For local development)
  - Download: https://maven.apache.org/download.cgi

### Optional Software
- **Postman** (For API testing)
  - Download: https://www.postman.com/downloads/
- **PostgreSQL 16** (For local development)
  - Download: https://www.postgresql.org/download/
- **RabbitMQ 3.12** (For local development)
  - Download: https://www.rabbitmq.com/download.html

## Quick Start with Docker

This is the **recommended** approach for running the application.

### Step 1: Clone the Repository
```bash
git clone <repository-url>
cd employee-management-system
```

### Step 2: Run the Setup Script
```bash
# Make script executable (if not already)
chmod +x setup.sh

# Run setup
./setup.sh
```

### Step 3: Verify Services
The script will automatically:
- Stop any existing containers
- Build the application
- Start all services (PostgreSQL, RabbitMQ, Application)
- Display access information

**Service URLs:**
- Application API: http://localhost:8080/api
- RabbitMQ Management: http://localhost:15672 (guest/guest)

### Step 4: Test the Application
```bash
# Test with curl (using admin credentials)
curl -u admin:admin123 http://localhost:8080/api/departments

# Or import Postman collection
# File: Employee-Management-System.postman_collection.json
```

### Managing Docker Services

**View Logs:**
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f app
docker-compose logs -f postgres
docker-compose logs -f rabbitmq
```

**Stop Services:**
```bash
docker-compose down
```

**Stop and Remove Data:**
```bash
docker-compose down -v
```

**Restart Services:**
```bash
docker-compose restart
```

**Rebuild Application:**
```bash
docker-compose up --build app
```

## Local Development Setup

For developers who want to run the application locally without Docker.

### Step 1: Install Prerequisites
Ensure Java 17+, Maven, PostgreSQL, and RabbitMQ are installed.

### Step 2: Setup Database
```bash
# Start PostgreSQL service
# Create database
createdb employeedb

# Or use psql
psql -U postgres
CREATE DATABASE employeedb;

# (Optional) Load sample data
psql -U postgres -d employeedb -f database-schema.sql
```

### Step 3: Setup RabbitMQ
```bash
# Start RabbitMQ service
# On macOS with Homebrew:
brew services start rabbitmq

# On Linux:
sudo systemctl start rabbitmq-server

# On Windows:
# Use RabbitMQ Service from Services panel
```

### Step 4: Configure Application
Edit `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/employeedb
    username: postgres  # Your PostgreSQL username
    password: password  # Your PostgreSQL password
  
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
```

### Step 5: Build and Run
```bash
# Build the application
mvn clean install

# Run the application
mvn spring-boot:run

# Or run the JAR
java -jar target/employee-management-system-1.0.0.jar
```

### Step 6: Verify
```bash
# Check if application is running
curl -u admin:admin123 http://localhost:8080/api/departments
```

## Configuration

### Environment Variables

The application supports configuration via environment variables:

| Variable | Description | Default |
|----------|-------------|---------|
| `DB_URL` | Database JDBC URL | `jdbc:postgresql://localhost:5432/employeedb` |
| `DB_USERNAME` | Database username | `postgres` |
| `DB_PASSWORD` | Database password | `password` |
| `RABBITMQ_HOST` | RabbitMQ host | `localhost` |
| `RABBITMQ_PORT` | RabbitMQ port | `5672` |
| `RABBITMQ_USERNAME` | RabbitMQ username | `guest` |
| `RABBITMQ_PASSWORD` | RabbitMQ password | `guest` |

### Spring Profiles

- **default**: Uses configuration from application.yml
- **test**: Used for testing (H2 in-memory database)

## Testing the Application

### 1. Using Postman

**Import Collection:**
1. Open Postman
2. Click "Import"
3. Select `Employee-Management-System.postman_collection.json`
4. Collection includes pre-configured requests

**Test Workflow:**
The collection includes a "Test Workflow" folder with a complete demo:
1. Create departments
2. Create employees (triggers RabbitMQ notification)
3. Create leave requests
4. Approve leave (triggers RabbitMQ notification)

### 2. Using cURL

**Create Department:**
```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{
    "departmentName": "Engineering",
    "location": "Building A"
  }'
```

**Create Employee:**
```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "John Doe",
    "email": "john@example.com",
    "departmentId": 1,
    "salary": 75000,
    "joiningDate": "2024-01-15"
  }'
```

**Get Employees (Paginated):**
```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?page=0&size=10&sortBy=fullName"
```

**Create Leave Request:**
```bash
curl -u user:user123 -X POST http://localhost:8080/api/leaves \
  -H "Content-Type: application/json" \
  -d '{
    "employeeId": 1,
    "startDate": "2024-03-01",
    "endDate": "2024-03-05",
    "reason": "Vacation"
  }'
```

**Approve Leave:**
```bash
curl -u admin:admin123 -X PUT http://localhost:8080/api/leaves/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "APPROVED"}'
```

### 3. Verify RabbitMQ Messages

1. Open RabbitMQ Management UI: http://localhost:15672
2. Login: guest/guest
3. Go to "Queues" tab
4. You should see two queues:
   - `employee.notification.queue`
   - `leave.notification.queue`
5. Check application logs for message processing

### 4. Run Automated Tests

```bash
# Run all tests
mvn test

# Run with coverage report
mvn clean test jacoco:report

# View coverage report
open target/site/jacoco/index.html
```

## Troubleshooting

### Issue: Port Already in Use

**Symptoms:**
```
Error starting ApplicationContext. Port 8080 is already in use
```

**Solution:**
```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>

# Or change application port
export SERVER_PORT=8081
```

### Issue: Database Connection Failed

**Symptoms:**
```
Unable to connect to database
```

**Solution:**
```bash
# Check PostgreSQL is running
docker-compose ps postgres

# Check database exists
docker exec -it employee-postgres psql -U postgres -l

# View database logs
docker-compose logs postgres
```

### Issue: RabbitMQ Connection Failed

**Symptoms:**
```
Failed to connect to RabbitMQ
```

**Solution:**
```bash
# Check RabbitMQ is running
docker-compose ps rabbitmq

# Check RabbitMQ health
docker exec -it employee-rabbitmq rabbitmq-diagnostics ping

# View RabbitMQ logs
docker-compose logs rabbitmq
```

### Issue: Tests Failing

**Solution:**
```bash
# Clean and rebuild
mvn clean install

# Run specific test
mvn test -Dtest=EmployeeServiceTest

# Skip tests temporarily
mvn clean install -DskipTests
```

### Issue: Docker Build Fails

**Solution:**
```bash
# Clean Docker cache
docker system prune -a

# Rebuild without cache
docker-compose build --no-cache

# Check Docker disk space
docker system df
```

### Issue: Permission Denied (setup.sh)

**Solution:**
```bash
# Make script executable
chmod +x setup.sh

# Or run with bash
bash setup.sh
```

### Issue: Application Starts but APIs Don't Work

**Check:**
1. Authentication credentials are correct
2. Database migrations completed
3. All services are healthy

```bash
# Check service health
docker-compose ps

# Check application logs
docker-compose logs app

# Test health endpoint (if available)
curl http://localhost:8080/actuator/health
```

## Additional Resources

- **README.md**: Complete documentation
- **IMPLEMENTATION_SUMMARY.md**: Project details and requirements
- **database-schema.sql**: Database structure and sample data
- **Postman Collection**: API examples and test data

## Support

For additional help:
1. Check application logs: `docker-compose logs app`
2. Check all logs: `docker-compose logs`
3. Review README.md for detailed documentation
4. Check GitHub issues (if available)

## Next Steps

After successful setup:
1. Import Postman collection
2. Run through "Test Workflow" in Postman
3. Check RabbitMQ UI to see message flow
4. Review application logs
5. Explore API endpoints
6. Run automated tests

---

**Happy Coding!** 🚀
