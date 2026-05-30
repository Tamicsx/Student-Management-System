-- =============================================================
-- Student Management System – PostgreSQL Setup Script
-- Run this in pgAdmin or psql before launching the application.
-- =============================================================

-- Step 1: Create the database
--   (Run this line as a superuser in psql, or use pgAdmin's UI)
CREATE DATABASE studentdb;

-- Step 2: Connect to the new database
\c studentdb

-- Step 3: Create the students table
--   NOTE: year_level is stored as VARCHAR because the app stores
--         human-readable strings ("1st Year", "2nd Year", etc.)
CREATE TABLE IF NOT EXISTS students (
    id         SERIAL       PRIMARY KEY,
    name       VARCHAR(100) NOT NULL,
    course     VARCHAR(50)  NOT NULL,
    year_level VARCHAR(20)  NOT NULL
);

-- Step 4 (optional): Insert sample data to verify the setup
INSERT INTO students (name, course, year_level) VALUES
    ('Juan dela Cruz',   'BSCS', '1st Year'),
    ('Maria Santos',     'BSIT', '2nd Year'),
    ('Pedro Reyes',      'BSCE', '3rd Year'),
    ('Ana Garcia',       'BSEE', '4th Year');

-- Step 5: Verify
SELECT * FROM students;
