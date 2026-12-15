-- ==============================================================================
-- EBDP Safe Additive Schema Migration (MySQL 8)
-- Preserves all existing tables and data. Never drops or resets tables.
-- ==============================================================================

-- 1. Extend users for email verification & OAuth-only accounts
ALTER TABLE users
    MODIFY COLUMN password_hash VARCHAR(255) NULL,
    ADD COLUMN IF NOT EXISTS email_verified TINYINT(1) NOT NULL DEFAULT 0;

-- 2. Extend cost_estimates to separate travel & other fees from repair subtotal
ALTER TABLE cost_estimates
    ADD COLUMN IF NOT EXISTS travel_fee DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    ADD COLUMN IF NOT EXISTS other_charges DECIMAL(12,2) NOT NULL DEFAULT 0.00;

-- 3. Ensure PLATFORM_OWNER role exists
INSERT IGNORE INTO roles (role_name) VALUES ('PLATFORM_OWNER');

-- 4. Commission Settings & Transactions
CREATE TABLE IF NOT EXISTS commission_settings (
    settings_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    commission_percent DECIMAL(5,2) NOT NULL DEFAULT 10.00,
    include_travel_fee TINYINT(1) NOT NULL DEFAULT 0,
    updated_by_user_id BIGINT NULL,
    updated_at DATETIME NOT NULL,
    CONSTRAINT fk_cs_user FOREIGN KEY (updated_by_user_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS commission_transactions (
    commission_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    request_id BIGINT NOT NULL UNIQUE,
    technician_id BIGINT NOT NULL,
    repair_amount DECIMAL(12,2) NOT NULL,
    travel_fee_excluded DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    commission_rate DECIMAL(5,2) NOT NULL,
    commission_amount DECIMAL(12,2) NOT NULL,
    technician_amount DECIMAL(12,2) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_ct_req FOREIGN KEY (request_id) REFERENCES repair_requests(request_id),
    CONSTRAINT fk_ct_tech FOREIGN KEY (technician_id) REFERENCES technicians(technician_id),
    INDEX idx_comm_tech (technician_id),
    INDEX idx_comm_created (created_at)
);

-- 5. Technician Subscription Plans & Subscriptions
CREATE TABLE IF NOT EXISTS subscription_plans (
    plan_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tier VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    duration_days INT NOT NULL DEFAULT 30,
    benefits VARCHAR(600) NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1
);

CREATE TABLE IF NOT EXISTS technician_subscriptions (
    subscription_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    technician_id BIGINT NOT NULL,
    plan_id BIGINT NOT NULL,
    start_date DATETIME NOT NULL,
    expiry_date DATETIME NOT NULL,
    status VARCHAR(30) NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    auto_renew_consent TINYINT(1) NOT NULL DEFAULT 0,
    payment_transaction_ref VARCHAR(120) NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_ts_tech FOREIGN KEY (technician_id) REFERENCES technicians(technician_id),
    CONSTRAINT fk_ts_plan FOREIGN KEY (plan_id) REFERENCES subscription_plans(plan_id),
    INDEX idx_sub_tech_status (technician_id, status),
    INDEX idx_sub_expiry (expiry_date)
);

-- 6. Featured Technician Listings
CREATE TABLE IF NOT EXISTS featured_listings (
    featured_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    technician_id BIGINT NOT NULL,
    campaign_title VARCHAR(150) NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    start_date DATETIME NOT NULL,
    expiry_date DATETIME NOT NULL,
    status VARCHAR(30) NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    payment_transaction_ref VARCHAR(120) NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_fl_tech FOREIGN KEY (technician_id) REFERENCES technicians(technician_id),
    INDEX idx_feat_status_expiry (status, expiry_date)
);

-- 7. Advertising Management & Tracking
CREATE TABLE IF NOT EXISTS advertisements (
    ad_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    advertiser_name VARCHAR(150) NOT NULL,
    title VARCHAR(160) NOT NULL,
    image_url VARCHAR(400) NOT NULL,
    destination_url VARCHAR(400) NOT NULL,
    placement VARCHAR(30) NOT NULL,
    price DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    start_date DATETIME NOT NULL,
    end_date DATETIME NOT NULL,
    active TINYINT(1) NOT NULL DEFAULT 1,
    approved TINYINT(1) NOT NULL DEFAULT 0,
    payment_status VARCHAR(20) NOT NULL,
    created_by_user_id BIGINT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_ad_user FOREIGN KEY (created_by_user_id) REFERENCES users(user_id),
    INDEX idx_ad_active_dates (active, approved, placement, start_date, end_date)
);

CREATE TABLE IF NOT EXISTS advertisement_impressions (
    impression_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ad_id BIGINT NOT NULL,
    viewer_ip_hash VARCHAR(64) NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_ai_ad FOREIGN KEY (ad_id) REFERENCES advertisements(ad_id),
    INDEX idx_ad_imp_ad (ad_id)
);

CREATE TABLE IF NOT EXISTS advertisement_clicks (
    click_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ad_id BIGINT NOT NULL,
    viewer_ip_hash VARCHAR(64) NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_ac_ad FOREIGN KEY (ad_id) REFERENCES advertisements(ad_id),
    INDEX idx_ad_click_ad (ad_id)
);

-- 8. OAuth, Password Reset, Email Verification, Payment Transactions, & Audit Logs
CREATE TABLE IF NOT EXISTS oauth_accounts (
    oauth_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    provider VARCHAR(30) NOT NULL,
    provider_user_id VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL,
    linked_at DATETIME NOT NULL,
    CONSTRAINT uk_oauth_provider_sub UNIQUE (provider, provider_user_id),
    CONSTRAINT fk_oa_user FOREIGN KEY (user_id) REFERENCES users(user_id)
);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    token_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(128) NOT NULL UNIQUE,
    expires_at DATETIME NOT NULL,
    used TINYINT(1) NOT NULL DEFAULT 0,
    used_at DATETIME NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_prt_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_prt_user (user_id)
);

CREATE TABLE IF NOT EXISTS email_verification_tokens (
    token_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(128) NOT NULL UNIQUE,
    expires_at DATETIME NOT NULL,
    used TINYINT(1) NOT NULL DEFAULT 0,
    used_at DATETIME NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_evt_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_evt_user (user_id)
);

CREATE TABLE IF NOT EXISTS payment_transactions (
    transaction_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    transaction_reference VARCHAR(120) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    purpose VARCHAR(30) NOT NULL,
    reference_entity_id BIGINT NOT NULL,
    amount DECIMAL(12,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'ETB',
    gateway_type VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    gateway_transaction_id VARCHAR(150) NULL,
    status_message VARCHAR(300) NULL,
    created_at DATETIME NOT NULL,
    verified_at DATETIME NULL,
    CONSTRAINT fk_pt_user FOREIGN KEY (user_id) REFERENCES users(user_id),
    INDEX idx_pt_user (user_id),
    INDEX idx_pt_purpose_status (purpose, status),
    INDEX idx_pt_created (created_at)
);

CREATE TABLE IF NOT EXISTS financial_audit_logs (
    audit_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    actor_user_id BIGINT NULL,
    action VARCHAR(120) NOT NULL,
    details VARCHAR(800) NOT NULL,
    created_at DATETIME NOT NULL,
    CONSTRAINT fk_fal_user FOREIGN KEY (actor_user_id) REFERENCES users(user_id),
    INDEX idx_fal_created (created_at)
);
