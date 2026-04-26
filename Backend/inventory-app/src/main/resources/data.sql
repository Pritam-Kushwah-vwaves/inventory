-- Disable FK checks
SET FOREIGN_KEY_CHECKS = 0;

-- =========================
-- USERS
-- =========================
INSERT IGNORE INTO USERS (ID, USERNAME, EMAIL, PASSWORD_HASH, FULL_NAME, ACTIVE, CREATED_AT, UPDATED_AT)
VALUES
(1, 'admin', 'admin@smartretail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlY.f0M6hK6i', 'Admin User', b'1', NOW(), NOW()),
(2, 'john', 'john@mail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlY.f0M6hK6i', 'John Doe', b'1', NOW(), NOW()),
(3, 'priya', 'priya@mail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlY.f0M6hK6i', 'Priya Sharma', b'1', NOW(), NOW()),
(4, 'amit', 'amit@mail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlY.f0M6hK6i', 'Amit Singh', b'1', NOW(), NOW()),
(5, 'neha', 'neha@mail.com', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlY.f0M6hK6i', 'Neha Gupta', b'1', NOW(), NOW());

-- =========================
-- ROLES
-- =========================
INSERT IGNORE INTO ROLES (ID, NAME, DESCRIPTION)
VALUES
(1, 'ADMIN', 'Administrator'),
(2, 'STAFF', 'Standard User');

-- =========================
-- USER_ROLES
-- =========================
INSERT IGNORE INTO USER_ROLES (USER_ID, ROLE_ID)
VALUES
(1, 1),
(2, 2),
(3, 2),
(4, 2),
(5, 2);

-- =========================
-- LOCATIONS
-- =========================
INSERT IGNORE INTO LOCATIONS
(ID, LOCATION_CODE, NAME, LOCATION_TYPE, ADDRESS, CITY, STATE, PIN_CODE, COUNTRY,
 MANAGER_NAME, MANAGER_EMAIL, MANAGER_PHONE, ACTIVE, CREATED_AT, UPDATED_AT)
VALUES
(1, 'WH-001', 'Main Warehouse', 'WAREHOUSE', '100 Industrial Ave', 'Mumbai', 'Maharashtra', '400001', 'India',
 'Raj Kumar', 'raj@warehouse.com', '9876543210', b'1', NOW(), NOW()),

(2, 'STORE-001', 'Retail Store A', 'STORE', '50 Market Road', 'Mumbai', 'Maharashtra', '400002', 'India',
 'Priya Sharma', 'priya@store.com', '9876543211', b'1', NOW(), NOW()),

(3, 'STORE-002', 'Retail Store B', 'STORE', 'MG Road', 'Delhi', 'Delhi', '110001', 'India',
 'Amit Singh', 'amit@store.com', '9876543212', b'1', NOW(), NOW()),

(4, 'WH-002', 'Secondary Warehouse', 'WAREHOUSE', 'Industrial Area', 'Pune', 'Maharashtra', '411001', 'India',
 'Neha Gupta', 'neha@warehouse.com', '9876543213', b'1', NOW(), NOW()),

(5, 'STORE-003', 'Retail Store C', 'STORE', 'Brigade Road', 'Bangalore', 'Karnataka', '560001', 'India',
 'Ravi Kumar', 'ravi@store.com', '9876543214', b'1', NOW(), NOW());

-- =========================
-- PRODUCTS
-- =========================
INSERT IGNORE INTO PRODUCTS
(ID, SKU, NAME, DESCRIPTION, CATEGORY, PRICE, COST_PRICE, UNIT,
 REORDER_LEVEL, REORDER_QUANTITY, ACTIVE, BARCODE, CREATED_AT, UPDATED_AT)
VALUES
(1, 'SKU-001', 'Mouse', 'Wireless Mouse', 'Electronics', 500, 300, 'pcs', 10, 50, b'1', '111', NOW(), NOW()),
(2, 'SKU-002', 'Keyboard', 'USB Keyboard', 'Electronics', 800, 500, 'pcs', 10, 50, b'1', '222', NOW(), NOW()),
(3, 'SKU-003', 'Monitor', '24 inch LED Monitor', 'Electronics', 12000, 9000, 'pcs', 5, 20, b'1', '333', NOW(), NOW()),
(4, 'SKU-004', 'Printer', 'Laser Printer', 'Electronics', 15000, 11000, 'pcs', 5, 15, b'1', '444', NOW(), NOW()),
(5, 'SKU-005', 'Laptop', 'Core i5 Laptop', 'Electronics', 60000, 50000, 'pcs', 3, 10, b'1', '555', NOW(), NOW());

-- =========================
-- SUPPLIERS
-- =========================
INSERT IGNORE INTO SUPPLIERS
(ID, SUPPLIER_CODE, NAME, CONTACT_PERSON, EMAIL, PHONE,
 ADDRESS, CITY, STATE, PIN_CODE, COUNTRY,
 ACTIVE, CREATED_AT, UPDATED_AT)
VALUES
(1, 'SUP-001', 'Tech Supplies Ltd', 'Vikram Singh', 'orders@tech.com', '02212345678',
 'Mumbai Address', 'Mumbai', 'Maharashtra', '400001', 'India', b'1', NOW(), NOW()),

(2, 'SUP-002', 'Global Electronics', 'Rahul Verma', 'sales@global.com', '02287654321',
 'Delhi Address', 'Delhi', 'Delhi', '110001', 'India', b'1', NOW(), NOW()),

(3, 'SUP-003', 'IT Distributors', 'Sanjay Patel', 'contact@itdist.com', '02012345678',
 'Pune Address', 'Pune', 'Maharashtra', '411001', 'India', b'1', NOW(), NOW()),

(4, 'SUP-004', 'Hardware Hub', 'Kiran Rao', 'info@hardware.com', '08012345678',
 'Bangalore Address', 'Bangalore', 'Karnataka', '560001', 'India', b'1', NOW(), NOW());

-- =========================
-- ORDERS
-- =========================
INSERT IGNORE INTO ORDERS
(ID, ORDER_NUMBER, SUPPLIER_ID, ORDER_DATE, ORDER_STATUS,
 TOTAL_AMOUNT, GRAND_TOTAL, CREATED_AT, UPDATED_AT)
VALUES
(1, 'ORD-001', 1, CURDATE(), 'PENDING', 10000, 10000, NOW(), NOW()),
(2, 'ORD-002', 2, CURDATE(), 'RECEIVED', 20000, 20000, NOW(), NOW()),
(3, 'ORD-003', 3, CURDATE(), 'SHIPPED', 15000, 15000, NOW(), NOW()),
(4, 'ORD-004', 1, CURDATE(), 'CANCELLED', 5000, 5000, NOW(), NOW());

-- =========================
-- ORDER_ITEMS
-- =========================
INSERT IGNORE INTO ORDER_ITEMS
(ID, ORDER_ID, PRODUCT_FK, QUANTITY_ORDERED, QUANTITY_RECEIVED,
 UNIT_PRICE, TOTAL_PRICE, CREATED_AT, UPDATED_AT)
VALUES
(1, 1, 1, 10, 0, 300, 3000, NOW(), NOW()),
(2, 2, 2, 20, 20, 500, 10000, NOW(), NOW()),
(3, 3, 3, 5, 5, 9000, 45000, NOW(), NOW()),
(4, 4, 1, 5, 0, 300, 1500, NOW(), NOW());

-- =========================
-- INVENTORY
-- =========================
INSERT IGNORE INTO INVENTORY
(ID, PRODUCT_FK, LOCATION_ID, QUANTITY_ON_HAND, QUANTITY_RESERVED,
 QUANTITY_AVAILABLE, MINIMUM_STOCK_LEVEL, MAXIMUM_STOCK_LEVEL,
 REORDER_POINT, BIN_LOCATION, CREATED_AT, UPDATED_AT)
VALUES
(1, 1, 1, 100, 0, 100, 10, 500, 10, 'A1', NOW(), NOW()),
(2, 2, 1, 80, 5, 75, 10, 300, 10, 'A2', NOW(), NOW()),
(3, 3, 2, 20, 2, 18, 5, 100, 5, 'B1', NOW(), NOW()),
(4, 4, 3, 15, 1, 14, 5, 50, 5, 'C1', NOW(), NOW()),
(5, 5, 4, 10, 0, 10, 3, 30, 3, 'D1', NOW(), NOW());

-- =========================
-- SALES
-- =========================
INSERT IGNORE INTO SALES
(ID, SALE_NUMBER, LOCATION_ID, SALE_DATE, SALE_STATUS,
 TOTAL_AMOUNT, CREATED_AT, UPDATED_AT)
VALUES
(1, 'SALE-001', 2, CURDATE(), 'COMPLETED', 500, NOW(), NOW()),
(2, 'SALE-002', 3, CURDATE(), 'COMPLETED', 800, NOW(), NOW()),
(3, 'SALE-003', 5, CURDATE(), 'PENDING', 12000, NOW(), NOW()),
(4, 'SALE-004', 2, CURDATE(), 'COMPLETED', 15000, NOW(), NOW());

-- =========================
-- SALES_ITEMS
-- =========================
INSERT IGNORE INTO SALES_ITEMS
(ID, SALE_ID, PRODUCT_FK, QUANTITY, UNIT_PRICE,
 TOTAL_PRICE, CREATED_AT, UPDATED_AT)
VALUES
(1, 1, 1, 1, 500, 500, NOW(), NOW()),
(2, 2, 2, 1, 800, 800, NOW(), NOW()),
(3, 3, 3, 1, 12000, 12000, NOW(), NOW()),
(4, 4, 4, 1, 15000, 15000, NOW(), NOW());

-- Enable FK checks
SET FOREIGN_KEY_CHECKS = 1;