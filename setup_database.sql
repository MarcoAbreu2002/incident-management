-- ========================================
-- MySQL Database Setup Script
-- Incident Management System
-- ========================================

-- 1. Create database
CREATE DATABASE IF NOT EXISTS incident_db 
    CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

-- 2. Create user (change password in production!)
CREATE USER IF NOT EXISTS 'incident_user'@'localhost' IDENTIFIED BY 'incident_password';

-- 3. Grant privileges
GRANT ALL PRIVILEGES ON incident_db.* TO 'incident_user'@'localhost';
FLUSH PRIVILEGES;

-- 4. Use the database
USE incident_db;

-- 5. Verify setup
SELECT 
    'Database created successfully!' AS Status,
    DATABASE() AS CurrentDatabase,
    USER() AS CurrentUser;

-- Optional: Show granted privileges
SHOW GRANTS FOR 'incident_user'@'localhost';

-- ========================================
-- Notes:
-- ========================================
-- Run this script as MySQL root user:
-- mysql -u root -p < setup_database.sql
--
-- Or run commands manually in MySQL Workbench
-- ========================================