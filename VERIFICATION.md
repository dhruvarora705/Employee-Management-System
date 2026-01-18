# Verification Checklist - Employee Management System

This document provides a comprehensive checklist to verify that all features of the Employee Management System are working correctly.

## Pre-Verification Setup

### Start the Application
```bash
# Using Docker (Recommended)
docker-compose up --build -d

# Wait for services to be ready
sleep 15

# Check all services are running
docker-compose ps
```

Expected output: All 3 services (postgres, rabbitmq, app) should be "Up" and "healthy"

## 1. Service Health Verification

### ✅ PostgreSQL Database
```bash
docker exec -it employee-postgres psql -U postgres -d employeedb -c "\dt"
```
**Expected**: Should list 3 tables (departments, employees, leave_requests)

### ✅ RabbitMQ
- Open: http://localhost:15672
- Login: guest/guest
- Check: Should see dashboard with 2 queues

### ✅ Application
```bash
curl -u admin:admin123 http://localhost:8080/api/departments
```
**Expected**: JSON response with success message

## 2. Authentication & Authorization

### ✅ Admin Access
```bash
# Admin should access all endpoints
curl -u admin:admin123 http://localhost:8080/api/departments
```
**Expected**: 200 OK with data

### ✅ User Access
```bash
# User should access read endpoints
curl -u user:user123 http://localhost:8080/api/departments
```
**Expected**: 200 OK with data

### ✅ User Restricted Access
```bash
# User should NOT create departments
curl -u user:user123 -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{"departmentName":"Test","location":"Test"}'
```
**Expected**: 403 Forbidden

### ✅ No Authentication
```bash
# Should fail without credentials
curl http://localhost:8080/api/departments
```
**Expected**: 401 Unauthorized

## 3. Department Management

### ✅ Create Department (Admin)
```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{
    "departmentName": "Engineering",
    "location": "Building A"
  }'
```
**Expected**: 201 Created with department data (note the departmentId for next steps)

### ✅ Get All Departments
```bash
curl -u admin:admin123 http://localhost:8080/api/departments
```
**Expected**: 200 OK with array including newly created department

### ✅ Get Department by ID
```bash
curl -u admin:admin123 http://localhost:8080/api/departments/1
```
**Expected**: 200 OK with specific department data

### ✅ Update Department (Admin)
```bash
curl -u admin:admin123 -X PUT http://localhost:8080/api/departments/1 \
  -H "Content-Type: application/json" \
  -d '{
    "departmentName": "Engineering",
    "location": "Building B"
  }'
```
**Expected**: 200 OK with updated department data

## 4. Employee Management

### ✅ Create Employee (Admin) - Triggers RabbitMQ
```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "John Doe",
    "email": "john.doe@company.com",
    "departmentId": 1,
    "salary": 75000,
    "joiningDate": "2024-01-15"
  }'
```
**Expected**: 
- 201 Created with employee data (note the employeeId)
- **Check RabbitMQ**: Should see message in employee.notification.queue
- **Check Logs**: Should see notification processing logs

```bash
docker-compose logs app | grep -i "employee notification"
```

### ✅ Get All Employees with Pagination
```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?page=0&size=10"
```
**Expected**: 200 OK with paginated response (content, totalElements, totalPages)

### ✅ Get Employees Sorted by Name
```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?sortBy=fullName&sortDirection=ASC"
```
**Expected**: 200 OK with employees sorted alphabetically

### ✅ Get Employees Filtered by Department
```bash
curl -u admin:admin123 "http://localhost:8080/api/employees?departmentId=1"
```
**Expected**: 200 OK with only employees from department 1

### ✅ Get Employee by ID
```bash
curl -u admin:admin123 http://localhost:8080/api/employees/1
```
**Expected**: 200 OK with employee details

### ✅ Update Employee (Admin)
```bash
curl -u admin:admin123 -X PUT http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "John Doe Updated",
    "email": "john.doe@company.com",
    "departmentId": 1,
    "salary": 80000,
    "joiningDate": "2024-01-15"
  }'
```
**Expected**: 200 OK with updated employee data

### ✅ Duplicate Email Validation
```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Jane Doe",
    "email": "john.doe@company.com",
    "departmentId": 1,
    "salary": 70000,
    "joiningDate": "2024-01-15"
  }'
```
**Expected**: 409 Conflict (duplicate email)

## 5. Leave Request Management

### ✅ Create Leave Request (User)
```bash
curl -u user:user123 -X POST http://localhost:8080/api/leaves \
  -H "Content-Type: application/json" \
  -d '{
    "employeeId": 1,
    "startDate": "2024-03-01",
    "endDate": "2024-03-05",
    "reason": "Family vacation"
  }'
```
**Expected**: 201 Created with leave request data (note the leaveId)

### ✅ Date Validation
```bash
curl -u user:user123 -X POST http://localhost:8080/api/leaves \
  -H "Content-Type: application/json" \
  -d '{
    "employeeId": 1,
    "startDate": "2024-03-10",
    "endDate": "2024-03-05",
    "reason": "Test"
  }'
```
**Expected**: 400 Bad Request (end date before start date)

### ✅ Update Leave Status (Admin) - Triggers RabbitMQ
```bash
curl -u admin:admin123 -X PUT http://localhost:8080/api/leaves/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "APPROVED"}'
```
**Expected**: 
- 200 OK with updated leave request
- **Check RabbitMQ**: Should see message in leave.notification.queue
- **Check Logs**: Should see notification processing logs

```bash
docker-compose logs app | grep -i "leave notification"
```

### ✅ Get Employee Leave Requests
```bash
curl -u admin:admin123 http://localhost:8080/api/leaves/employee/1
```
**Expected**: 200 OK with array of leave requests for employee

### ✅ Get Leave Request by ID
```bash
curl -u admin:admin123 http://localhost:8080/api/leaves/1
```
**Expected**: 200 OK with leave request details

### ✅ Get All Leave Requests (Admin Only)
```bash
curl -u admin:admin123 http://localhost:8080/api/leaves
```
**Expected**: 200 OK with all leave requests

### ✅ User Cannot Access All Leave Requests
```bash
curl -u user:user123 http://localhost:8080/api/leaves
```
**Expected**: 403 Forbidden

## 6. Department-Employee Relationship

### ✅ Get Department Employees
```bash
curl -u admin:admin123 http://localhost:8080/api/departments/1/employees
```
**Expected**: 200 OK with employees in that department

### ✅ Cannot Delete Department with Employees
```bash
curl -u admin:admin123 -X DELETE http://localhost:8080/api/departments/1
```
**Expected**: 400 Bad Request or 409 Conflict (department has employees)

### ✅ Delete Employee First, Then Department
```bash
# Delete employee
curl -u admin:admin123 -X DELETE http://localhost:8080/api/employees/1

# Now delete department should work
curl -u admin:admin123 -X DELETE http://localhost:8080/api/departments/1
```
**Expected**: Both return 200 OK

## 7. RabbitMQ Verification

### ✅ Check RabbitMQ Management UI
1. Open: http://localhost:15672
2. Login: guest/guest
3. Go to "Queues" tab
4. Verify two queues exist:
   - employee.notification.queue
   - leave.notification.queue

### ✅ Check Message Processing
```bash
# View application logs for message consumption
docker-compose logs app | grep -i "notification"
```
**Expected**: Should see:
- "Publishing employee notification"
- "Received employee notification"
- "Simulating Email Sending"
- "Publishing leave notification"
- "Received leave notification"

### ✅ Check Exchange
1. In RabbitMQ UI, go to "Exchanges" tab
2. Verify "employee.exchange" exists
3. Click on it to see bindings to queues

## 8. Error Handling

### ✅ Resource Not Found
```bash
curl -u admin:admin123 http://localhost:8080/api/employees/99999
```
**Expected**: 404 Not Found with error message

### ✅ Validation Errors
```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "",
    "email": "invalid-email",
    "departmentId": 1
  }'
```
**Expected**: 400 Bad Request with validation error details

### ✅ Invalid JSON
```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d 'invalid json'
```
**Expected**: 400 Bad Request

## 9. Testing

### ✅ Run All Tests
```bash
mvn test
```
**Expected**: All tests pass (BUILD SUCCESS)

### ✅ Check Test Coverage
```bash
mvn test jacoco:report
open target/site/jacoco/index.html
```
**Expected**: Coverage report shows >= 70% line coverage

## 10. Docker Verification

### ✅ All Services Running
```bash
docker-compose ps
```
**Expected**: All services show "Up" status

### ✅ Health Checks
```bash
# PostgreSQL health
docker exec employee-postgres pg_isready -U postgres

# RabbitMQ health
docker exec employee-rabbitmq rabbitmq-diagnostics ping
```
**Expected**: Both return success status

### ✅ Network Connectivity
```bash
# Test app can reach database
docker exec employee-app ping -c 1 postgres

# Test app can reach RabbitMQ
docker exec employee-app ping -c 1 rabbitmq
```
**Expected**: Successful pings

### ✅ Data Persistence
```bash
# Stop services
docker-compose down

# Start services again
docker-compose up -d

# Check data still exists
curl -u admin:admin123 http://localhost:8080/api/departments
```
**Expected**: Previously created data should still exist (volumes persist data)

## 11. Postman Collection

### ✅ Import Collection
1. Open Postman
2. Import `Employee-Management-System.postman_collection.json`
3. Verify collection appears with 4 folders

### ✅ Run Test Workflow
Execute requests in "Test Workflow" folder in order:
1. Create Department (Engineering)
2. Create Department (HR)
3. Create Employee (John)
4. Create Employee (Jane)
5. Create Leave Request
6. Approve Leave Request

**Expected**: All requests should succeed with appropriate status codes

## 12. Documentation

### ✅ README.md
- Complete and well-formatted
- Includes all required sections
- Code examples work

### ✅ SETUP.md
- Clear setup instructions
- Troubleshooting section helpful

### ✅ IMPLEMENTATION_SUMMARY.md
- Comprehensive overview
- All requirements covered

### ✅ Database Schema
```bash
# Check schema file exists and is valid
psql -U postgres -d testdb -f database-schema.sql
```
**Expected**: Script executes without errors

## Verification Summary

After completing all checks above, you should have verified:

- ✅ All 3 Docker services running and healthy
- ✅ Authentication and authorization working
- ✅ All CRUD operations for departments
- ✅ All CRUD operations for employees
- ✅ All operations for leave requests
- ✅ Pagination, sorting, and filtering
- ✅ RabbitMQ notifications working
- ✅ Message publishing and consumption
- ✅ Error handling and validation
- ✅ Data persistence
- ✅ Security (ADMIN vs USER roles)
- ✅ Tests passing with good coverage
- ✅ Documentation complete

## Common Issues During Verification

### Issue: Some tests fail
```bash
# Clean and rebuild
mvn clean install
```

### Issue: RabbitMQ messages not appearing
```bash
# Check RabbitMQ logs
docker-compose logs rabbitmq

# Restart services
docker-compose restart
```

### Issue: Database connection errors
```bash
# Check PostgreSQL is ready
docker-compose logs postgres

# Verify connection
docker exec -it employee-postgres psql -U postgres -d employeedb
```

## Final Verification Command

Run this comprehensive test:
```bash
# Create department
DEPT_ID=$(curl -s -u admin:admin123 -X POST http://localhost:8080/api/departments \
  -H "Content-Type: application/json" \
  -d '{"departmentName":"Test Dept","location":"Test"}' | jq -r '.data.departmentId')

# Create employee (triggers notification)
EMP_ID=$(curl -s -u admin:admin123 -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d "{\"fullName\":\"Test User\",\"email\":\"test@test.com\",\"departmentId\":$DEPT_ID,\"salary\":50000,\"joiningDate\":\"2024-01-01\"}" | jq -r '.data.employeeId')

# Create leave request
LEAVE_ID=$(curl -s -u admin:admin123 -X POST http://localhost:8080/api/leaves \
  -H "Content-Type: application/json" \
  -d "{\"employeeId\":$EMP_ID,\"startDate\":\"2024-03-01\",\"endDate\":\"2024-03-05\",\"reason\":\"Test\"}" | jq -r '.data.leaveId')

# Approve leave (triggers notification)
curl -s -u admin:admin123 -X PUT http://localhost:8080/api/leaves/$LEAVE_ID/status \
  -H "Content-Type: application/json" \
  -d '{"status":"APPROVED"}'

# Check logs for notifications
echo "\nChecking for notifications in logs..."
docker-compose logs app | grep -i "notification" | tail -10
```

If this completes successfully with notification logs appearing, the system is working correctly! ✅

---

**Last Updated**: January 2026  
**Status**: All features verified and working ✅
