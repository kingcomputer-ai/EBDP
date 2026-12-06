-- ============================================================
-- Ethiopian Business Digital Platform (EBDP)
-- Debre Berhan, Ethiopia
-- Third year Frist semester Project Database Schema (MySQL 8.0+)
-- Matches Project Report Section 3.12 & Appendix A
-- ============================================================

CREATE DATABASE IF NOT EXISTS ebdp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ebdp;

-- 1. Table: users
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS services;
DROP TABLE IF EXISTS businesses;
DROP TABLE IF EXISTS categories;
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50) NOT NULL UNIQUE,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20) NOT NULL, -- 'CUSTOMER', 'OWNER', 'ADMIN'
    enabled       BOOLEAN NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- 2. Table: categories
CREATE TABLE categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(60) NOT NULL UNIQUE,
    description VARCHAR(255)
) ENGINE=InnoDB;

-- 3. Table: businesses
CREATE TABLE businesses (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id    BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description TEXT,
    phone       VARCHAR(20),
    address     VARCHAR(150),
    status      VARCHAR(10) NOT NULL DEFAULT 'PENDING', -- 'PENDING', 'APPROVED', 'REJECTED'
    rejection_reason VARCHAR(255),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (owner_id) REFERENCES users(id) ON DELETE RESTRICT,
    FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- 4. Table: services
CREATE TABLE services (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    business_id BIGINT NOT NULL,
    name        VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    price_info  VARCHAR(100),
    FOREIGN KEY (business_id) REFERENCES businesses(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- 5. Table: reviews
CREATE TABLE reviews (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    business_id BIGINT NOT NULL,
    customer_id BIGINT NOT NULL,
    rating      INT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment     VARCHAR(500),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (business_id, customer_id),
    FOREIGN KEY (business_id) REFERENCES businesses(id) ON DELETE CASCADE,
    FOREIGN KEY (customer_id) REFERENCES users(id) ON DELETE RESTRICT
) ENGINE=InnoDB;

-- ============================================================
-- SEED DATA FOR DEBRE BERHAN BUSINESSES
-- Passwords all encoded with BCrypt:
-- admin / admin123        -> $2a$10$7Z2vN3aB1yN.PzWv9w.u9egkEcf88oYpT.Rkgd1QxGqH7eJ5W.Hte
-- abebe_owner / owner123  -> $2a$10$8jVwO7P9b8f.6S8p0aB8ce6oN.5gBfq4G4T4qE7P1R3b0X2M0V6XW
-- tigist_owner / owner123 -> $2a$10$8jVwO7P9b8f.6S8p0aB8ce6oN.5gBfq4G4T4qE7P1R3b0X2M0V6XW
-- kebede_cust / cust123   -> $2a$10$hLz5D9x5g1W8oF2uK3sSkeR.g1Z5oY3rB5rE8uK4yL3qP1V9xZ3wK
-- ============================================================

-- Users
INSERT INTO users (id, username, email, password_hash, role, enabled) VALUES
(1, 'admin', 'admin@ebdp.et', '$2a$10$7Z2vN3aB1yN.PzWv9w.u9egkEcf88oYpT.Rkgd1QxGqH7eJ5W.Hte', 'ADMIN', 1),
(2, 'abebe_owner', 'abebe@gmail.com', '$2a$10$8jVwO7P9b8f.6S8p0aB8ce6oN.5gBfq4G4T4qE7P1R3b0X2M0V6XW', 'OWNER', 1),
(3, 'tigist_owner', 'tigist@gmail.com', '$2a$10$8jVwO7P9b8f.6S8p0aB8ce6oN.5gBfq4G4T4qE7P1R3b0X2M0V6XW', 'OWNER', 1),
(4, 'kebede_cust', 'kebede@gmail.com', '$2a$10$hLz5D9x5g1W8oF2uK3sSkeR.g1Z5oY3rB5rE8uK4yL3qP1V9xZ3wK', 'CUSTOMER', 1),
(5, 'almaz_cust', 'almaz@gmail.com', '$2a$10$hLz5D9x5g1W8oF2uK3sSkeR.g1Z5oY3rB5rE8uK4yL3qP1V9xZ3wK', 'CUSTOMER', 1);

-- Categories in Debre Berhan
INSERT INTO categories (id, name, description) VALUES
(1, 'Electrician & Wiring', 'Residential and industrial electrical installation, wiring, and maintenance'),
(2, 'Plumbing & Water Systems', 'Pipe fixing, drainage, water tank installation, and sanitary works'),
(3, 'Computer & Mobile Repair', 'Computer diagnostics, laptop repair, OS install, phone screen repair'),
(4, 'Printing & Stationery', 'Book binding, digital color printing, photocopies, flyers, business cards'),
(5, 'Private Tutoring', 'Mathematics, Physics, English, and Programming private tutoring for students'),
(6, 'Woodwork & Furniture', 'Custom sofas, beds, wooden doors, and kitchen cabinets'),
(7, 'Tailoring & Traditional Clothes', 'Custom Ethiopian Habesha Kemis, modern suits, and tailoring adjustments'),
(8, 'Auto Repair & Garage', 'Engine maintenance, tire replacement, brake service, car bodywork');

-- Businesses in Debre Birhan
INSERT INTO businesses (id, owner_id, category_id, name, description, phone, address, status, rejection_reason) VALUES
(1, 2, 3, 'Debre Birhan Tech Solutions', 'Expert computer maintenance, laptop repairs, network setup, and software installation in Debre Berhan city.', '+251911223344', 'Kebele 02, Near DB University Main Gate', 'APPROVED', NULL),
(2, 2, 1, 'Semien Light & Power Works', 'Licensed electrical contractor offering home wiring, generator maintenance, and circuit breaker installations.', '+251911556677', 'Kebele 04, Next to Commercial Bank of Ethiopia', 'APPROVED', NULL),
(3, 3, 4, 'Taffese Modern Printing Center', 'High-quality digital color printing, binding, banner printing, and photocopy services for students and businesses.', '+251922334455', 'Kebele 03, Near Taffese Hall', 'APPROVED', NULL),
(4, 3, 2, 'Selam Plumbing Services', 'Fast and reliable plumbing repair, leakage fixing, pump installation, and modern bathroom fittings.', '+251933445566', 'Kebele 07, Post Office Road', 'APPROVED', NULL),
(5, 2, 5, 'Debre Birhan Academic Tutors', 'Experienced university-level and high school tutors for Natural Science, Maths, and English.', '+251944556677', 'Kebele 01, City Center Mall, 2nd Floor', 'PENDING', NULL),
(6, 3, 8, 'Abyssinia Fast Auto Garage', 'Complete vehicle overhaul, wheel alignment, oil changes, and electrical diagnosis.', '+251955667788', 'Kebele 09, Addis Ababa Exit Road', 'REJECTED', 'Please provide a valid trade license registration number in your description.');

-- Services
INSERT INTO services (id, business_id, name, description, price_info) VALUES
(1, 1, 'Laptop Diagnostic & OS Installation', 'Full virus scan, hardware check, Windows/Linux install', '450 ETB'),
(2, 1, 'Screen & Keyboard Replacement', 'High quality OEM replacement parts with warranty', 'From 1,200 ETB'),
(3, 1, 'Network Cable & Router Setup', 'Office and home Wi-Fi configuration and cabling', '800 ETB per setup'),
(4, 2, 'Home Electrical Wiring', 'Complete wiring for newly constructed homes or apartments', 'Negotiable / per room'),
(5, 2, 'Short Circuit & Fuse Repair', 'Emergency response troubleshooting and circuit breaker fixes', '350 ETB'),
(6, 3, 'Thesis & Document Binding', 'Spiral and hard-cover book binding for university students', '80 ETB per book'),
(7, 3, 'Color Poster & Banner Printing', 'High resolution vinyl and canvas color printouts', '150 ETB / sq meter'),
(8, 4, 'Water Leakage Repair', 'Quick diagnosis and repair of broken pipes and valves', '300 ETB'),
(9, 4, 'Water Tank Installation', 'Plumbing connections for Rotto water tanks and booster pumps', '1,500 ETB'),
(10, 5, 'Grade 9-12 Mathematics Tutoring', 'One-on-one weekend and evening study sessions', '500 ETB / month');

-- Customer Reviews
INSERT INTO reviews (id, business_id, customer_id, rating, comment) VALUES
(1, 1, 4, 5, 'Debre Birhan Tech Solutions fixed my laptop in 2 hours before my exam! Excellent work.'),
(2, 2, 4, 4, 'Semien Light did clean electrical wiring at my new shop. Very professional.'),
(3, 3, 5, 5, 'Printed my senior graduation research poster here. The color quality was sharp and fast service!'),
(4, 4, 5, 4, 'Quick response when our pipe burst in Kebele 07. Fair pricing and neat work.');
