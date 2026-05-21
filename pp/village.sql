CREATE DATABASE IF NOT EXISTS village_management;

USE village_management;

CREATE TABLE citizens (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100),
    gender VARCHAR(10),
    age INT,
    occupation VARCHAR(100)
);

INSERT INTO
    citizens (name, gender, age, occupation)
VALUES ('Rahul', 'Male', 25, 'Farmer'),
    (
        'Priya',
        'Female',
        30,
        'Teacher'
    );