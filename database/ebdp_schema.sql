-- ============================================================
-- EBDP - Ethiopian Business Digital Platform
-- Database Schema for Debre Birhan, Ethiopia
-- MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS ebdp_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ebdp_db;

-- ============================================================
-- TABLE: roles
-- ============================================================
CREATE TABLE IF NOT EXISTS roles (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    name    VARCHAR(50) NOT NULL UNIQUE
) ENGINE=InnoDB;

INSERT INTO roles (name) VALUES ('ROLE_CUSTOMER'), ('ROLE_BUSINESS_OWNER'), ('ROLE_ADMIN');

-- ============================================================
-- TABLE: users
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name       VARCHAR(150) NOT NULL,
    email           VARCHAR(255) NOT NULL UNIQUE,
    phone           VARCHAR(20),
    password_hash   VARCHAR(255) NOT NULL,
    role_id         BIGINT NOT NULL,
    is_active       TINYINT(1) NOT NULL DEFAULT 1,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: categories
-- ============================================================
CREATE TABLE IF NOT EXISTS categories (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    icon        VARCHAR(100) DEFAULT 'bi-grid',
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

INSERT INTO categories (name, description, icon) VALUES
('Food & Restaurant',    'Restaurants, cafes, and food vendors',           'bi-cup-hot'),
('Retail & Shopping',    'Shops, supermarkets, and retail stores',          'bi-bag'),
('Healthcare',           'Hospitals, clinics, pharmacies',                  'bi-heart-pulse'),
('Education',            'Schools, tutoring, and training centers',         'bi-book'),
('Technology & IT',      'Software, repairs, and tech services',            'bi-cpu'),
('Finance & Banking',    'Banks, insurance, and financial services',        'bi-bank'),
('Transport & Logistics','Transport, delivery, and logistics services',     'bi-truck'),
('Hotel & Tourism',      'Hotels, guesthouses, and tourism',                'bi-building'),
('Beauty & Wellness',    'Salons, spas, and beauty services',               'bi-scissors'),
('Construction',         'Building, renovation, and hardware',              'bi-hammer'),
('Agriculture',          'Farming supplies and agri-services',              'bi-tree'),
('Other',                'Other local businesses',                          'bi-three-dots');

-- ============================================================
-- TABLE: businesses
-- ============================================================
CREATE TABLE IF NOT EXISTS businesses (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    owner_id        BIGINT NOT NULL,
    category_id     BIGINT NOT NULL,
    name            VARCHAR(200) NOT NULL,
    description     TEXT,
    address         VARCHAR(300),
    phone           VARCHAR(20),
    email           VARCHAR(255),
    website         VARCHAR(255),
    working_hours   VARCHAR(200) DEFAULT 'Mon-Sat 8:00-18:00',
    logo_url        VARCHAR(500),
    status          ENUM('PENDING','APPROVED','REJECTED') NOT NULL DEFAULT 'PENDING',
    rejection_reason TEXT,
    avg_rating      DECIMAL(3,2) DEFAULT 0.00,
    review_count    INT DEFAULT 0,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_businesses_owner    FOREIGN KEY (owner_id)    REFERENCES users(id),
    CONSTRAINT fk_businesses_category FOREIGN KEY (category_id) REFERENCES categories(id)
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: services
-- ============================================================
CREATE TABLE IF NOT EXISTS services (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    business_id     BIGINT NOT NULL,
    name            VARCHAR(200) NOT NULL,
    description     TEXT,
    price           DECIMAL(12,2),
    price_unit      VARCHAR(50) DEFAULT 'per item',
    duration        VARCHAR(100),
    is_available    TINYINT(1) NOT NULL DEFAULT 1,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_services_business FOREIGN KEY (business_id) REFERENCES businesses(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- ============================================================
-- TABLE: reviews
-- ============================================================
CREATE TABLE IF NOT EXISTS reviews (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    business_id     BIGINT NOT NULL,
    customer_id     BIGINT NOT NULL,
    rating          TINYINT NOT NULL CHECK (rating BETWEEN 1 AND 5),
    comment         TEXT,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uq_review_per_customer (business_id, customer_id),
    CONSTRAINT fk_reviews_business FOREIGN KEY (business_id) REFERENCES businesses(id) ON DELETE CASCADE,
    CONSTRAINT fk_reviews_customer FOREIGN KEY (customer_id) REFERENCES users(id)
) ENGINE=InnoDB;

-- ============================================================
-- Seed Admin User (password: Admin@1234 - BCrypt hashed)
-- ============================================================
INSERT INTO users (full_name, email, phone, password_hash, role_id, is_active)
VALUES (
    'System Administrator',
    'admin@ebdp.et',
    '+251911000000',
    '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBpwTyMhmZWEDm',
    (SELECT id FROM roles WHERE name='ROLE_ADMIN'),
    1
);

-- ============================================================
-- Seed Demo Business Owner (password: Owner@1234)
-- ============================================================
INSERT INTO users (full_name, email, phone, password_hash, role_id, is_active)
VALUES (
    'Demo Business Owner',
    'owner@ebdp.et',
    '+251922000000',
    '$2a$10$Ei4GpDCRxXuQWiELelEh9e.dKqGJdKbFjhQAEv3xh1jgkbEELFvWu',
    (SELECT id FROM roles WHERE name='ROLE_BUSINESS_OWNER'),
    1
);

-- ============================================================
-- Seed Demo Customer (password: Customer@1234)
-- ============================================================
INSERT INTO users (full_name, email, phone, password_hash, role_id, is_active)
VALUES (
    'Demo Customer',
    'customer@ebdp.et',
    '+251933000000',
    '$2a$10$7kWDWPZL1N5B4nfFOxEf5.9XvQoKs0Y0N9hEzAIMbXuYS1JQUI1Oq',
    (SELECT id FROM roles WHERE name='ROLE_CUSTOMER'),
    1
);

-- ============================================================
-- Seed Demo Businesses
-- ============================================================
INSERT INTO businesses (owner_id, category_id, name, description, address, phone, email, working_hours, status, avg_rating, review_count)
VALUES
(
    (SELECT id FROM users WHERE email='owner@ebdp.et'),
    (SELECT id FROM categories WHERE name='Food & Restaurant'),
    'Lalibela Restaurant',
    'Authentic Ethiopian cuisine in the heart of Debre Birhan. We serve traditional injera with various wots.',
    'Churchill Ave, Debre Birhan',
    '+251118202020',
    'lalibela@ebdp.et',
    'Mon-Sun 7:00-22:00',
    'APPROVED',
    4.50,
    2
),
(
    (SELECT id FROM users WHERE email='owner@ebdp.et'),
    (SELECT id FROM categories WHERE name='Technology & IT'),
    'DB Tech Solutions',
    'Professional IT services including software development, computer repair, and networking solutions.',
    'Kebele 03, Debre Birhan',
    '+251118202021',
    'dbtech@ebdp.et',
    'Mon-Fri 8:00-18:00',
    'APPROVED',
    4.00,
    1
);

-- Seed Services
INSERT INTO services (business_id, name, description, price, price_unit, duration)
SELECT b.id, 'Full Ethiopian Breakfast', 'Firfir, eggs, and tea', 150.00, 'per person', '30 min'
FROM businesses b WHERE b.name='Lalibela Restaurant';

INSERT INTO services (business_id, name, description, price, price_unit, duration)
SELECT b.id, 'Traditional Lunch Combo', 'Injera with 3 wots', 200.00, 'per person', '45 min'
FROM businesses b WHERE b.name='Lalibela Restaurant';

INSERT INTO services (business_id, name, description, price, price_unit, duration)
SELECT b.id, 'Computer Repair', 'Hardware/software diagnosis and repair', 500.00, 'per job', '1-3 days'
FROM businesses b WHERE b.name='DB Tech Solutions';

INSERT INTO services (business_id, name, description, price, price_unit, duration)
SELECT b.id, 'Website Development', 'Custom business website', 15000.00, 'per project', '2-4 weeks'
FROM businesses b WHERE b.name='DB Tech Solutions';

-- Seed Reviews
INSERT INTO reviews (business_id, customer_id, rating, comment)
SELECT b.id, u.id, 5, 'Excellent food and great service. Highly recommended!'
FROM businesses b, users u
WHERE b.name='Lalibela Restaurant' AND u.email='customer@ebdp.et';

INSERT INTO reviews (business_id, customer_id, rating, comment)
SELECT b.id, u.id, 4, 'Good IT services. Fixed my laptop quickly.'
FROM businesses b, users u
WHERE b.name='DB Tech Solutions' AND u.email='customer@ebdp.et';
