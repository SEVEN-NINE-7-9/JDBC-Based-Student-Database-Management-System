-- ============================================================
--  WEEK 8 – Student Database Setup Script
--  Run this in MySQL before starting the Java application.
--
--  mysql -u root -p < setup.sql
-- ============================================================

CREATE DATABASE IF NOT EXISTS college;
USE college;

CREATE TABLE IF NOT EXISTS student (
    id     INT PRIMARY KEY,
    name   VARCHAR(50)  NOT NULL,
    course VARCHAR(50)  NOT NULL
);

-- Optional: seed some sample data to test with
INSERT IGNORE INTO student VALUES (101, 'Aarav Sharma',   'Computer Science');
INSERT IGNORE INTO student VALUES (102, 'Priya Patel',    'Information Technology');
INSERT IGNORE INTO student VALUES (103, 'Rohit Mehta',    'Electronics');
INSERT IGNORE INTO student VALUES (104, 'Sneha Joshi',    'Mechanical Engineering');
INSERT IGNORE INTO student VALUES (105, 'Vikram Nair',    'Civil Engineering');

SELECT 'Database and table created successfully!' AS Status;
SELECT * FROM student;
