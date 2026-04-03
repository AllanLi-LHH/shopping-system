-- Item Service Database Initialization
-- Database: item_db

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS item_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE item_db;

-- Create items table (basic properties)
CREATE TABLE IF NOT EXISTS items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL,
    upc VARCHAR(50) UNIQUE,
    category VARCHAR(100) NOT NULL,
    available_quantity INT NOT NULL DEFAULT 0,
    reserved_quantity INT NOT NULL DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_category (category),
    INDEX idx_name (name),
    INDEX idx_upc (upc),
    INDEX idx_created_at (created_at),
    
    CHECK (available_quantity >= 0),
    CHECK (reserved_quantity >= 0),
    CHECK (unit_price > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Insert sample items (optional)
INSERT INTO items (name, unit_price, upc, category, available_quantity, reserved_quantity) VALUES
('iPhone 15 Pro', 999.99, 'UPC-001-IPHONE15PRO', 'Electronics', 100, 0),
('MacBook Pro 16"', 2499.99, 'UPC-002-MACBOOKPRO16', 'Electronics', 50, 0),
('AirPods Pro', 249.99, 'UPC-003-AIRPODSPRO', 'Electronics', 200, 0),
('iPad Air', 599.99, 'UPC-004-IPADAIR', 'Electronics', 150, 0),
('Apple Watch Series 9', 399.99, 'UPC-005-APPLEWATCH9', 'Electronics', 120, 0),
('Nike Air Max', 129.99, 'UPC-006-NIKEAIRMAX', 'Shoes', 80, 0),
('Adidas Ultraboost', 179.99, 'UPC-007-ADIDASULTRA', 'Shoes', 60, 0),
('Samsung Galaxy S24', 899.99, 'UPC-008-GALAXYS24', 'Electronics', 90, 0),
('Sony WH-1000XM5', 349.99, 'UPC-009-SONYWH1000XM5', 'Electronics', 70, 0),
('Kindle Paperwhite', 139.99, 'UPC-010-KINDLEPPW', 'Electronics', 110, 0)
ON DUPLICATE KEY UPDATE name=name;

-- Show table structure
DESCRIBE items;

-- Show created data
SELECT id, name, unit_price, category, available_quantity FROM items;

-- Notes:
-- 1. Item detailed properties (description, imageUrls, metadata) are stored in MongoDB (item_detail_db)
-- 2. Both databases use the same item ID for synchronization
-- 3. MongoDB collection: item_details with _id matching items.id
