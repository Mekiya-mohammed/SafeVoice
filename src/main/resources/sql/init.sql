-- SafeVoice Database Initialization Script
-- Run: mysql -u root -p < init.sql

CREATE DATABASE IF NOT EXISTS safevoice
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE safevoice;

CREATE TABLE IF NOT EXISTS reports (
    report_id     VARCHAR(10)  NOT NULL PRIMARY KEY,
    title         VARCHAR(255) NOT NULL,
    description   TEXT         NOT NULL,
    category      VARCHAR(50)  NOT NULL,
    priority      VARCHAR(20)  NOT NULL,
    status        VARCHAR(20)  NOT NULL DEFAULT 'Pending',
    evidence_file VARCHAR(500) DEFAULT NULL,
    admin_notes   TEXT         DEFAULT NULL,
    date_created  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_category CHECK (category IN ('Bullying', 'Harassment', 'Cheating', 'Facility Issue')),
    CONSTRAINT chk_priority CHECK (priority IN ('Low', 'Medium', 'High', 'Critical')),
    CONSTRAINT chk_status   CHECK (status IN ('Pending', 'In Progress', 'Resolved'))
);

CREATE TABLE IF NOT EXISTS admin (
    admin_id  INT          NOT NULL AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(100) NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL
);

-- Default admin account (username: admin, password: admin123)
INSERT INTO admin (username, password)
SELECT 'admin', 'admin123'
WHERE NOT EXISTS (SELECT 1 FROM admin WHERE username = 'admin');
