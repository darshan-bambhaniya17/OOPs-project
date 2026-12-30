-- SVNIT Portal Database Schema
CREATE DATABASE IF NOT EXISTS msd;
USE msd;

-- Users table (Students, Professors, Admins, TAs)
CREATE TABLE IF NOT EXISTS users (
    email VARCHAR(255) PRIMARY KEY,
    password VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    role ENUM('STUDENT', 'PROFESSOR', 'ADMIN', 'TA') NOT NULL,
    semester INT DEFAULT 1
);

-- Courses table
CREATE TABLE IF NOT EXISTS courses (
    code VARCHAR(50) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    semester INT NOT NULL,
    credits INT NOT NULL,
    prof_email VARCHAR(255),
    enrollment_limit INT DEFAULT 50,
    syllabus TEXT,
    timings VARCHAR(255),
    FOREIGN KEY (prof_email) REFERENCES users(email) ON DELETE SET NULL
);

-- Course Prerequisites
CREATE TABLE IF NOT EXISTS prerequisites (
    course_code VARCHAR(50),
    prereq_code VARCHAR(50),
    PRIMARY KEY (course_code, prereq_code),
    FOREIGN KEY (course_code) REFERENCES courses(code) ON DELETE CASCADE,
    FOREIGN KEY (prereq_code) REFERENCES courses(code) ON DELETE CASCADE
);

-- Course Registrations (Enrolled Students & Grades)
CREATE TABLE IF NOT EXISTS registrations (
    student_email VARCHAR(255),
    course_code VARCHAR(50),
    grade VARCHAR(5), -- null if not yet graded
    PRIMARY KEY (student_email, course_code),
    FOREIGN KEY (student_email) REFERENCES users(email) ON DELETE CASCADE,
    FOREIGN KEY (course_code) REFERENCES courses(code) ON DELETE CASCADE
);

-- Complaints table
CREATE TABLE IF NOT EXISTS complaints (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_email VARCHAR(255),
    description TEXT NOT NULL,
    status ENUM('Pending', 'Resolved') DEFAULT 'Pending',
    FOREIGN KEY (student_email) REFERENCES users(email) ON DELETE CASCADE
);

-- Feedback table
CREATE TABLE IF NOT EXISTS feedbacks (
    id INT AUTO_INCREMENT PRIMARY KEY,
    student_email VARCHAR(255),
    course_code VARCHAR(50),
    feedback_text TEXT,
    rating INT, -- (1-5)
    FOREIGN KEY (student_email) REFERENCES users(email) ON DELETE CASCADE,
    FOREIGN KEY (course_code) REFERENCES courses(code) ON DELETE CASCADE
);

-- Drop Deadline Setting (using a single-row settings table)
CREATE TABLE IF NOT EXISTS settings (
    `key` VARCHAR(50) PRIMARY KEY,
    `value` VARCHAR(50)
);

INSERT IGNORE INTO settings (`key`, `value`) VALUES ('drop_deadline_passed', 'false');

-- Insert default admin
INSERT IGNORE INTO users (email, password, name, role, semester) 
VALUES ('admin@svnit', 'svnit1961', 'System Admin', 'ADMIN', 0);
