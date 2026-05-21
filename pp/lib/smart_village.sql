CREATE DATABASE smart_village;

USE smart_village;

-- USERS TABLE

CREATE TABLE users (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100),
    password VARCHAR(100),
    role VARCHAR(20)
);

INSERT INTO
    users (username, password, role)
VALUES ('admin', 'admin123', 'admin'),
    ('user', 'user123', 'user');

-- CITIZENS TABLE

CREATE TABLE citizens (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    age INT,
    gender VARCHAR(20),
    occupation VARCHAR(100),
    mobile VARCHAR(20)
);

INSERT INTO
    citizens (
        name,
        age,
        gender,
        occupation,
        mobile
    )
VALUES (
        'Rahul Sharma',
        28,
        'Male',
        'Farmer',
        '9876543210'
    ),
    (
        'Priya Singh',
        24,
        'Female',
        'Teacher',
        '9876543211'
    );

-- COMPLAINTS TABLE

CREATE TABLE complaints (
    id INT PRIMARY KEY AUTO_INCREMENT,
    citizen_name VARCHAR(100),
    issue VARCHAR(200),
    category VARCHAR(100),
    status VARCHAR(50),
    priority VARCHAR(50)
);

INSERT INTO
    complaints (
        citizen_name,
        issue,
        category,
        status,
        priority
    )
VALUES (
        'Rahul',
        'Water Supply Problem',
        'Water',
        'Pending',
        'High'
    );

-- BUDGET TABLE

CREATE TABLE budget (
    id INT PRIMARY KEY AUTO_INCREMENT,
    department VARCHAR(100),
    allocated DOUBLE,
    used_amount DOUBLE
);

INSERT INTO
    budget (
        department,
        allocated,
        used_amount
    )
VALUES ('Road', 500000, 250000),
    ('Health', 300000, 150000),
    ('Education', 200000, 120000);