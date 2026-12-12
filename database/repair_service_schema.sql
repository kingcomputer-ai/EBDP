-- Debre Birhan Smart Repair Service Management System
-- MySQL 8+. Creates the repair-service tables used by the current Spring Boot entities.
-- Back up any existing database before applying schema changes.

CREATE DATABASE IF NOT EXISTS ebdp_repair
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ebdp_repair;

CREATE TABLE IF NOT EXISTS users (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL,
  email VARCHAR(100) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  technician_verified BOOLEAN NOT NULL DEFAULT FALSE,
  phone VARCHAR(30),
  profile_image TEXT,
  created_at DATETIME(6),
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_username (username),
  UNIQUE KEY uk_users_email (email),
  KEY idx_users_role_verified (role, technician_verified)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS technician_profiles (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  display_name VARCHAR(100),
  description VARCHAR(1200),
  specializations VARCHAR(500),
  workshop_name VARCHAR(150),
  service_areas VARCHAR(500),
  availability VARCHAR(200),
  updated_at DATETIME(6),
  PRIMARY KEY (id),
  UNIQUE KEY uk_technician_profiles_user (user_id),
  CONSTRAINT fk_technician_profiles_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS repair_requests (
  id BIGINT NOT NULL AUTO_INCREMENT,
  customer_id BIGINT NOT NULL,
  technician_id BIGINT,
  category VARCHAR(100) NOT NULL,
  title VARCHAR(150) NOT NULL,
  description VARCHAR(2000) NOT NULL,
  service_mode VARCHAR(30) NOT NULL,
  service_address VARCHAR(500),
  workshop_name VARCHAR(150),
  preferred_date DATETIME(6),
  status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
  estimated_cost DECIMAL(10,2),
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6),
  PRIMARY KEY (id),
  KEY idx_repair_requests_customer (customer_id, created_at),
  KEY idx_repair_requests_technician (technician_id, created_at),
  KEY idx_repair_requests_status (status, created_at),
  CONSTRAINT fk_repair_requests_customer FOREIGN KEY (customer_id) REFERENCES users(id),
  CONSTRAINT fk_repair_requests_technician FOREIGN KEY (technician_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS appointments (
  id BIGINT NOT NULL AUTO_INCREMENT,
  repair_request_id BIGINT NOT NULL,
  scheduled_at DATETIME(6),
  status VARCHAR(24) NOT NULL DEFAULT 'REQUESTED',
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_appointments_repair_request (repair_request_id),
  KEY idx_appointments_scheduled_at (scheduled_at),
  CONSTRAINT fk_appointments_repair_request FOREIGN KEY (repair_request_id) REFERENCES repair_requests(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS repair_reviews (
  id BIGINT NOT NULL AUTO_INCREMENT,
  repair_request_id BIGINT NOT NULL,
  customer_id BIGINT NOT NULL,
  technician_id BIGINT NOT NULL,
  rating INT NOT NULL,
  comment VARCHAR(1000),
  approved BOOLEAN NOT NULL DEFAULT FALSE,
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_repair_reviews_request (repair_request_id),
  KEY idx_repair_reviews_technician_approved (technician_id, approved, created_at),
  CONSTRAINT fk_repair_reviews_request FOREIGN KEY (repair_request_id) REFERENCES repair_requests(id),
  CONSTRAINT fk_repair_reviews_customer FOREIGN KEY (customer_id) REFERENCES users(id),
  CONSTRAINT fk_repair_reviews_technician FOREIGN KEY (technician_id) REFERENCES users(id),
  CONSTRAINT chk_repair_reviews_rating CHECK (rating BETWEEN 1 AND 5)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS repair_complaints (
  id BIGINT NOT NULL AUTO_INCREMENT,
  repair_request_id BIGINT NOT NULL,
  customer_id BIGINT NOT NULL,
  description VARCHAR(1500) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
  admin_note VARCHAR(1000),
  created_at DATETIME(6) NOT NULL,
  updated_at DATETIME(6),
  PRIMARY KEY (id),
  KEY idx_repair_complaints_customer (customer_id, created_at),
  KEY idx_repair_complaints_status (status, created_at),
  CONSTRAINT fk_repair_complaints_request FOREIGN KEY (repair_request_id) REFERENCES repair_requests(id),
  CONSTRAINT fk_repair_complaints_customer FOREIGN KEY (customer_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS repair_messages (
  id BIGINT NOT NULL AUTO_INCREMENT,
  repair_request_id BIGINT NOT NULL,
  sender_id BIGINT NOT NULL,
  recipient_id BIGINT NOT NULL,
  body VARCHAR(2000) NOT NULL,
  read_at DATETIME(6),
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_repair_messages_request_created (repair_request_id, created_at),
  KEY idx_repair_messages_recipient_read (recipient_id, read_at),
  CONSTRAINT fk_repair_messages_request FOREIGN KEY (repair_request_id) REFERENCES repair_requests(id),
  CONSTRAINT fk_repair_messages_sender FOREIGN KEY (sender_id) REFERENCES users(id),
  CONSTRAINT fk_repair_messages_recipient FOREIGN KEY (recipient_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS platform_notifications (
  id BIGINT NOT NULL AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  title VARCHAR(120) NOT NULL,
  message VARCHAR(1000) NOT NULL,
  read_at DATETIME(6),
  created_at DATETIME(6) NOT NULL,
  PRIMARY KEY (id),
  KEY idx_platform_notifications_user_created (user_id, created_at),
  KEY idx_platform_notifications_user_read (user_id, read_at),
  CONSTRAINT fk_platform_notifications_user FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS repair_payments (
  id BIGINT NOT NULL AUTO_INCREMENT,
  repair_request_id BIGINT NOT NULL,
  customer_id BIGINT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  method VARCHAR(24) NOT NULL,
  reference VARCHAR(120),
  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  submitted_at DATETIME(6) NOT NULL,
  reviewed_at DATETIME(6),
  PRIMARY KEY (id),
  KEY idx_repair_payments_customer (customer_id, submitted_at),
  KEY idx_repair_payments_request (repair_request_id),
  KEY idx_repair_payments_status (status),
  CONSTRAINT fk_repair_payments_request FOREIGN KEY (repair_request_id) REFERENCES repair_requests(id),
  CONSTRAINT fk_repair_payments_customer FOREIGN KEY (customer_id) REFERENCES users(id),
  CONSTRAINT chk_repair_payments_amount CHECK (amount > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
