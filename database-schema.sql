-- Create Database
CREATE DATABASE employeedb;

-- Connect to database
\c employeedb;

-- Departments Table
CREATE TABLE departments (
    department_id BIGSERIAL PRIMARY KEY,
    department_name VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Employees Table
CREATE TABLE employees (
    employee_id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    department_id BIGINT NOT NULL,
    salary DECIMAL(15, 2),
    joining_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (department_id) REFERENCES departments(department_id)
);

-- Leave Requests Table
CREATE TABLE leave_requests (
    leave_id BIGSERIAL PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    reason TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id),
    CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED'))
);

-- Indexes for better performance
CREATE INDEX idx_employees_department ON employees(department_id);
CREATE INDEX idx_employees_email ON employees(email);
CREATE INDEX idx_leave_requests_employee ON leave_requests(employee_id);
CREATE INDEX idx_leave_requests_status ON leave_requests(status);

-- Insert sample departments
INSERT INTO departments (department_name, location) VALUES
    ('Engineering', 'Building A, Floor 3'),
    ('Human Resources', 'Building B, Floor 1'),
    ('Sales', 'Building A, Floor 2'),
    ('Marketing', 'Building C, Floor 1');

-- Insert sample employees
INSERT INTO employees (full_name, email, department_id, salary, joining_date) VALUES
    ('John Smith', 'john.smith@company.com', 1, 75000.00, '2023-01-15'),
    ('Jane Doe', 'jane.doe@company.com', 2, 65000.00, '2023-02-01'),
    ('Mike Johnson', 'mike.johnson@company.com', 1, 80000.00, '2023-03-10'),
    ('Sarah Williams', 'sarah.williams@company.com', 3, 70000.00, '2023-04-05'),
    ('Tom Brown', 'tom.brown@company.com', 4, 68000.00, '2023-05-20');

-- Insert sample leave requests
INSERT INTO leave_requests (employee_id, start_date, end_date, status, reason) VALUES
    (1, '2024-03-01', '2024-03-05', 'PENDING', 'Family vacation'),
    (2, '2024-02-15', '2024-02-16', 'APPROVED', 'Medical appointment'),
    (3, '2024-04-10', '2024-04-15', 'PENDING', 'Personal work'),
    (4, '2024-03-20', '2024-03-22', 'REJECTED', 'Conference'),
    (1, '2024-05-01', '2024-05-03', 'APPROVED', 'Wedding');
