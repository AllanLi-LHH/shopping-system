-- Account Service Database Initialization
-- Database: account_db

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS account_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE account_db;

-- Create accounts table
CREATE TABLE IF NOT EXISTS accounts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    username VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    shipping_address VARCHAR(500),
    billing_address VARCHAR(500),
    
    -- Embedded payment method fields
    card_type VARCHAR(50),
    card_number VARCHAR(255),
    card_holder_name VARCHAR(255),
    expiry_date VARCHAR(10),
    
    role VARCHAR(50) NOT NULL DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_email (email),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert sample data (optional)
-- Password is BCrypt encoded "password123"
INSERT INTO accounts (email, username, password, role, shipping_address, billing_address) VALUES
('admin@example.com', 'admin', '$2a$10$N9qo8uLOickgx2ZMRZoMye/Np6D8qL5MJqZpYXqWvL5fZ5L5fZ5fZ', 'ADMIN', '123 Admin St, City, Country', '123 Admin St, City, Country'),
('user@example.com', 'john_doe', '$2a$10$N9qo8uLOickgx2ZMRZoMye/Np6D8qL5MJqZpYXqWvL5fZ5L5fZ5fZ', 'USER', '456 User Ave, City, Country', '456 User Ave, City, Country')
ON DUPLICATE KEY UPDATE email=email;

-- Show table structure
DESCRIBE accounts;

-- Show created data
SELECT id, email, username, role, created_at FROM accounts;
