-- ============================================================================
-- CareCircle - Family Elderly Care & Health Management System
-- Relational MySQL Schema (Fully Normalized, Production-Grade, UTC Timezone)
-- ============================================================================

CREATE DATABASE IF NOT EXISTS carecircle CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE carecircle;

SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------------------------------------------------------
-- 1. AUTHENTICATION & USER MANAGEMENT
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS users;
CREATE TABLE users (
    id VARCHAR(36) PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) UNIQUE NOT NULL,
    phone_number VARCHAR(20) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role ENUM('senior', 'family_member', 'caregiver', 'admin') NOT NULL DEFAULT 'family_member',
    profile_image_url VARCHAR(500) NULL,
    date_of_birth DATE NULL,
    gender ENUM('male', 'female', 'other') NULL,
    blood_group VARCHAR(10) NULL,
    preferred_language VARCHAR(10) NOT NULL DEFAULT 'en', -- 'en' or 'te' (Telugu)
    timezone VARCHAR(50) NOT NULL DEFAULT 'Asia/Kolkata',
    senior_mode_enabled BOOLEAN NOT NULL DEFAULT FALSE,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    is_verified BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_user_email (email),
    INDEX idx_user_phone (phone_number),
    INDEX idx_user_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS user_sessions;
CREATE TABLE user_sessions (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    refresh_token_hash VARCHAR(255) NOT NULL,
    device_info VARCHAR(255) NULL,
    ip_address VARCHAR(45) NULL,
    is_revoked BOOLEAN NOT NULL DEFAULT FALSE,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_session_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_session_token (refresh_token_hash),
    INDEX idx_session_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS devices;
CREATE TABLE devices (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    fcm_token VARCHAR(500) NOT NULL,
    device_type ENUM('android', 'ios', 'web') NOT NULL DEFAULT 'android',
    model VARCHAR(100) NULL,
    os_version VARCHAR(50) NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    last_active_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_device_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_device_user (user_id),
    INDEX idx_device_token (fcm_token(191))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS otp_verifications;
CREATE TABLE otp_verifications (
    id VARCHAR(36) PRIMARY KEY,
    contact_value VARCHAR(160) NOT NULL, -- email or phone
    otp_code VARCHAR(10) NOT NULL,
    purpose ENUM('registration', 'login', 'password_reset', 'phone_verify') NOT NULL,
    is_used BOOLEAN NOT NULL DEFAULT FALSE,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_otp_lookup (contact_value, purpose, is_used)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 2. FAMILY CIRCLE MODULE
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS family_circles;
CREATE TABLE family_circles (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    description TEXT NULL,
    avatar_url VARCHAR(500) NULL,
    invite_code VARCHAR(12) UNIQUE NOT NULL,
    created_by VARCHAR(36) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_family_creator FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT,
    INDEX idx_family_code (invite_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS family_members;
CREATE TABLE family_members (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    relationship VARCHAR(50) NOT NULL, -- e.g. 'Grandmother', 'Grandson', 'Daughter', 'Caregiver'
    role ENUM('admin', 'member', 'elderly', 'caregiver') NOT NULL DEFAULT 'member',
    is_primary_elderly BOOLEAN NOT NULL DEFAULT FALSE,
    status ENUM('active', 'inactive', 'pending') NOT NULL DEFAULT 'active',
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_member_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_member_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_family_user (family_id, user_id),
    INDEX idx_family_member_role (family_id, role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS family_invitations;
CREATE TABLE family_invitations (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    invited_by VARCHAR(36) NOT NULL,
    recipient_contact VARCHAR(160) NOT NULL,
    intended_role ENUM('admin', 'member', 'elderly', 'caregiver') NOT NULL DEFAULT 'member',
    relationship VARCHAR(50) NULL,
    invite_code VARCHAR(12) NOT NULL,
    status ENUM('pending', 'accepted', 'rejected', 'expired') NOT NULL DEFAULT 'pending',
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_invite_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_invite_user FOREIGN KEY (invited_by) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_invite_code (invite_code),
    INDEX idx_invite_contact (recipient_contact)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS family_permissions;
CREATE TABLE family_permissions (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    can_manage_medicines BOOLEAN NOT NULL DEFAULT TRUE,
    can_view_health BOOLEAN NOT NULL DEFAULT TRUE,
    can_manage_appointments BOOLEAN NOT NULL DEFAULT TRUE,
    can_receive_sos BOOLEAN NOT NULL DEFAULT TRUE,
    can_manage_finances BOOLEAN NOT NULL DEFAULT FALSE,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_perm_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_perm_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_perm_family_user (family_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 3. MEDICINE MANAGEMENT & REMINDERS
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS medicines;
CREATE TABLE medicines (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    elderly_id VARCHAR(36) NOT NULL,
    name VARCHAR(160) NOT NULL,
    dosage VARCHAR(80) NOT NULL, -- e.g. "500 mg", "1 tablet"
    medicine_type ENUM('tablet', 'capsule', 'syrup', 'injection', 'drops', 'inhaler', 'ointment', 'other') NOT NULL DEFAULT 'tablet',
    instructions TEXT NULL, -- e.g. "Take with plenty of warm water"
    prescribing_doctor VARCHAR(120) NULL,
    image_url VARCHAR(500) NULL,
    start_date DATE NOT NULL,
    end_date DATE NULL,
    frequency ENUM('daily', 'specific_days', 'alternate_days', 'as_needed') NOT NULL DEFAULT 'daily',
    days_of_week VARCHAR(30) NULL, -- e.g. "MON,WED,FRI"
    before_after_food ENUM('before_food', 'after_food', 'with_food', 'no_restriction') NOT NULL DEFAULT 'after_food',
    color_code VARCHAR(20) DEFAULT '#7134B5',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_med_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_med_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_med_family_elderly (family_id, elderly_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS medicine_schedules;
CREATE TABLE medicine_schedules (
    id VARCHAR(36) PRIMARY KEY,
    medicine_id VARCHAR(36) NOT NULL,
    reminder_time TIME NOT NULL, -- e.g. 08:00:00, 13:00:00, 20:00:00
    dose_quantity VARCHAR(50) NOT NULL DEFAULT '1',
    time_of_day ENUM('morning', 'afternoon', 'evening', 'night') NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sched_med FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE CASCADE,
    INDEX idx_sched_time (reminder_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS medicine_logs;
CREATE TABLE medicine_logs (
    id VARCHAR(36) PRIMARY KEY,
    medicine_id VARCHAR(36) NOT NULL,
    schedule_id VARCHAR(36) NULL,
    elderly_id VARCHAR(36) NOT NULL,
    scheduled_for DATETIME NOT NULL,
    taken_at DATETIME NULL,
    status ENUM('pending', 'taken', 'snoozed', 'skipped', 'missed') NOT NULL DEFAULT 'pending',
    confirmed_by VARCHAR(36) NULL, -- user who clicked taken (elderly or grandson)
    notes VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_log_med FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE CASCADE,
    CONSTRAINT fk_log_sched FOREIGN KEY (schedule_id) REFERENCES medicine_schedules(id) ON DELETE SET NULL,
    CONSTRAINT fk_log_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_log_confirmer FOREIGN KEY (confirmed_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_log_scheduled (elderly_id, scheduled_for),
    INDEX idx_log_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS medicine_stock;
CREATE TABLE medicine_stock (
    id VARCHAR(36) PRIMARY KEY,
    medicine_id VARCHAR(36) UNIQUE NOT NULL,
    current_stock INT NOT NULL DEFAULT 0,
    low_stock_threshold INT NOT NULL DEFAULT 5,
    unit VARCHAR(30) NOT NULL DEFAULT 'tablets',
    daily_consumption INT NOT NULL DEFAULT 1,
    last_refill_date DATE NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_stock_med FOREIGN KEY (medicine_id) REFERENCES medicines(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 4. EMERGENCY SOS & LOCATION SHARING
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS emergency_contacts;
CREATE TABLE emergency_contacts (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    elderly_id VARCHAR(36) NOT NULL,
    name VARCHAR(120) NOT NULL,
    relationship VARCHAR(50) NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    is_primary BOOLEAN NOT NULL DEFAULT FALSE,
    priority_order INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_econtact_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_econtact_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_econtact_elderly (elderly_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS emergency_alerts;
CREATE TABLE emergency_alerts (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    elderly_id VARCHAR(36) NOT NULL,
    latitude DECIMAL(10, 8) NULL,
    longitude DECIMAL(11, 8) NULL,
    location_address TEXT NULL,
    trigger_type ENUM('sos_button', 'fall_detected', 'missed_checkin', 'critical_health') NOT NULL DEFAULT 'sos_button',
    status ENUM('active', 'acknowledged', 'resolved') NOT NULL DEFAULT 'active',
    trigger_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    resolved_by VARCHAR(36) NULL,
    resolution_notes TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_alert_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_alert_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_alert_resolver FOREIGN KEY (resolved_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_alert_status (status),
    INDEX idx_alert_family (family_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS emergency_acknowledgements;
CREATE TABLE emergency_acknowledgements (
    id VARCHAR(36) PRIMARY KEY,
    alert_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    response_message VARCHAR(255) NULL,
    acknowledged_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_ack_alert FOREIGN KEY (alert_id) REFERENCES emergency_alerts(id) ON DELETE CASCADE,
    CONSTRAINT fk_ack_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS user_locations;
CREATE TABLE user_locations (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    family_id VARCHAR(36) NOT NULL,
    latitude DECIMAL(10, 8) NOT NULL,
    longitude DECIMAL(11, 8) NOT NULL,
    accuracy_meters FLOAT NULL,
    address TEXT NULL,
    battery_level INT NULL,
    is_sharing_enabled BOOLEAN NOT NULL DEFAULT TRUE,
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_loc_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_loc_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    INDEX idx_loc_family (family_id),
    INDEX idx_loc_user (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 5. HEALTH MONITORING
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS health_records;
CREATE TABLE health_records (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    elderly_id VARCHAR(36) NOT NULL,
    metric_type ENUM(
        'blood_pressure_systolic',
        'blood_pressure_diastolic',
        'blood_glucose',
        'heart_rate',
        'spo2',
        'weight',
        'temperature',
        'sleep_hours',
        'steps'
    ) NOT NULL,
    metric_value DECIMAL(8, 2) NOT NULL,
    secondary_value DECIMAL(8, 2) NULL, -- e.g. diastolic when metric is systolic
    unit VARCHAR(20) NOT NULL, -- 'mmHg', 'mg/dL', 'bpm', '%', 'kg', '°F', 'hours', 'steps'
    meal_context ENUM('fasting', 'before_meal', 'after_meal', 'bedtime', 'random') NULL,
    notes TEXT NULL,
    source ENUM('manual', 'health_connect', 'wearable', 'doctor_visit') NOT NULL DEFAULT 'manual',
    recorded_at DATETIME NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_health_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_health_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_health_metric (elderly_id, metric_type, recorded_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS health_device_connections;
CREATE TABLE health_device_connections (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    device_name VARCHAR(120) NOT NULL,
    provider ENUM('health_connect', 'google_fit', 'fitbit', 'apple_health', 'custom_wearable') NOT NULL,
    sync_status ENUM('active', 'paused', 'error') NOT NULL DEFAULT 'active',
    last_sync_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_hdevice_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 6. DOCTOR APPOINTMENTS & MEDICAL DOCUMENTS
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS doctors;
CREATE TABLE doctors (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    name VARCHAR(120) NOT NULL,
    specialization VARCHAR(100) NOT NULL,
    clinic_hospital VARCHAR(160) NOT NULL,
    phone VARCHAR(20) NULL,
    email VARCHAR(160) NULL,
    address TEXT NULL,
    notes TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_doc_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS appointments;
CREATE TABLE appointments (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    elderly_id VARCHAR(36) NOT NULL,
    doctor_id VARCHAR(36) NULL,
    doctor_name VARCHAR(120) NOT NULL,
    specialization VARCHAR(100) NULL,
    clinic_hospital VARCHAR(160) NULL,
    appointment_date DATETIME NOT NULL,
    reason VARCHAR(255) NOT NULL,
    status ENUM('scheduled', 'completed', 'cancelled', 'rescheduled') NOT NULL DEFAULT 'scheduled',
    reminder_sent BOOLEAN NOT NULL DEFAULT FALSE,
    notes TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_appt_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_appt_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_appt_doc FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE SET NULL,
    INDEX idx_appt_date (appointment_date),
    INDEX idx_appt_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS medical_documents;
CREATE TABLE medical_documents (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    elderly_id VARCHAR(36) NOT NULL,
    appointment_id VARCHAR(36) NULL,
    title VARCHAR(200) NOT NULL,
    document_type ENUM('prescription', 'lab_report', 'scan', 'discharge_summary', 'insurance', 'doctor_notes', 'other') NOT NULL DEFAULT 'prescription',
    file_url VARCHAR(500) NOT NULL,
    file_size_bytes INT NULL,
    mime_type VARCHAR(100) NULL,
    uploaded_by VARCHAR(36) NOT NULL,
    notes TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_doc_vault_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_doc_vault_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_doc_vault_uploader FOREIGN KEY (uploaded_by) REFERENCES users(id) ON DELETE RESTRICT,
    CONSTRAINT fk_doc_vault_appt FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE SET NULL,
    INDEX idx_doc_type (family_id, document_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 7. DAILY CARE, TASKS, SAFETY CHECK-INS & HYDRATION
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS daily_tasks;
CREATE TABLE daily_tasks (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    elderly_id VARCHAR(36) NOT NULL,
    title VARCHAR(160) NOT NULL,
    description TEXT NULL,
    category ENUM('breakfast', 'lunch', 'dinner', 'water', 'walking', 'exercise', 'bathing', 'medicine', 'other') NOT NULL DEFAULT 'other',
    scheduled_time TIME NOT NULL,
    is_recurring BOOLEAN NOT NULL DEFAULT TRUE,
    created_by VARCHAR(36) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_task_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_task_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_task_creator FOREIGN KEY (created_by) REFERENCES users(id) ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS task_assignments;
CREATE TABLE task_assignments (
    id VARCHAR(36) PRIMARY KEY,
    task_id VARCHAR(36) NOT NULL,
    assigned_to VARCHAR(36) NULL,
    target_date DATE NOT NULL,
    status ENUM('pending', 'completed', 'skipped') NOT NULL DEFAULT 'pending',
    completed_at DATETIME NULL,
    completed_by VARCHAR(36) NULL,
    notes VARCHAR(255) NULL,
    CONSTRAINT fk_assign_task FOREIGN KEY (task_id) REFERENCES daily_tasks(id) ON DELETE CASCADE,
    CONSTRAINT fk_assign_user FOREIGN KEY (assigned_to) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_assign_completer FOREIGN KEY (completed_by) REFERENCES users(id) ON DELETE SET NULL,
    INDEX idx_assign_date (target_date, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS daily_checkins;
CREATE TABLE daily_checkins (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    elderly_id VARCHAR(36) NOT NULL,
    status ENUM('good', 'unwell', 'need_help') NOT NULL,
    notes VARCHAR(255) NULL,
    checkin_time TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_checkin_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_checkin_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_checkin_elderly (elderly_id, checkin_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS meal_schedules;
CREATE TABLE meal_schedules (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    elderly_id VARCHAR(36) NOT NULL,
    meal_type ENUM('breakfast', 'lunch', 'snack', 'dinner') NOT NULL,
    reminder_time TIME NOT NULL,
    description VARCHAR(255) NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_meal_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_meal_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS water_schedules;
CREATE TABLE water_schedules (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    elderly_id VARCHAR(36) NOT NULL,
    interval_minutes INT NOT NULL DEFAULT 120, -- every 2 hours
    daily_goal_ml INT NOT NULL DEFAULT 2000,
    reminder_start_time TIME NOT NULL DEFAULT '08:00:00',
    reminder_end_time TIME NOT NULL DEFAULT '20:00:00',
    current_intake_ml INT NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_water_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_water_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 8. CAREGIVER MARKETPLACE
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS service_categories;
CREATE TABLE service_categories (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT NULL,
    icon_name VARCHAR(50) NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS services;
CREATE TABLE services (
    id VARCHAR(36) PRIMARY KEY,
    category_id VARCHAR(36) NOT NULL,
    name VARCHAR(120) NOT NULL,
    description TEXT NULL,
    base_price DECIMAL(10, 2) NOT NULL,
    unit VARCHAR(30) NOT NULL DEFAULT 'hour',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_serv_cat FOREIGN KEY (category_id) REFERENCES service_categories(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS caregivers;
CREATE TABLE caregivers (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) UNIQUE NOT NULL,
    title VARCHAR(120) NOT NULL, -- e.g. "Certified Geriatric Nurse"
    bio TEXT NULL,
    service_category_id VARCHAR(36) NOT NULL,
    experience_years INT NOT NULL DEFAULT 1,
    service_area VARCHAR(160) NOT NULL, -- e.g. "Hyderabad - Banjara Hills & Jubilee Hills"
    hourly_rate DECIMAL(10, 2) NOT NULL,
    daily_rate DECIMAL(10, 2) NULL,
    verification_status ENUM('pending', 'approved', 'rejected', 'suspended') NOT NULL DEFAULT 'pending',
    verified_by VARCHAR(36) NULL,
    verified_at TIMESTAMP NULL,
    rating_average DECIMAL(3, 2) NOT NULL DEFAULT 5.0,
    total_reviews INT NOT NULL DEFAULT 0,
    documents_url VARCHAR(500) NULL,
    is_available BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_cg_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_cg_cat FOREIGN KEY (service_category_id) REFERENCES service_categories(id) ON DELETE RESTRICT,
    INDEX idx_cg_status (verification_status, is_available)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS bookings;
CREATE TABLE bookings (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    elderly_id VARCHAR(36) NOT NULL,
    caregiver_id VARCHAR(36) NOT NULL,
    service_id VARCHAR(36) NOT NULL,
    booking_start DATETIME NOT NULL,
    booking_end DATETIME NOT NULL,
    total_price DECIMAL(10, 2) NOT NULL,
    status ENUM('pending', 'confirmed', 'completed', 'cancelled', 'rejected') NOT NULL DEFAULT 'pending',
    family_notes TEXT NULL,
    caregiver_notes TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_bk_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_bk_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_bk_caregiver FOREIGN KEY (caregiver_id) REFERENCES caregivers(id) ON DELETE RESTRICT,
    CONSTRAINT fk_bk_service FOREIGN KEY (service_id) REFERENCES services(id) ON DELETE RESTRICT,
    INDEX idx_bk_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS reviews;
CREATE TABLE reviews (
    id VARCHAR(36) PRIMARY KEY,
    booking_id VARCHAR(36) UNIQUE NOT NULL,
    family_id VARCHAR(36) NOT NULL,
    caregiver_id VARCHAR(36) NOT NULL,
    rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5),
    review_text TEXT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rev_bk FOREIGN KEY (booking_id) REFERENCES bookings(id) ON DELETE CASCADE,
    CONSTRAINT fk_rev_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_rev_cg FOREIGN KEY (caregiver_id) REFERENCES caregivers(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 9. FAMILY EXPENSES MANAGEMENT
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS expense_categories;
CREATE TABLE expense_categories (
    id VARCHAR(36) PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    icon VARCHAR(50) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS expenses;
CREATE TABLE expenses (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    elderly_id VARCHAR(36) NULL,
    category_id VARCHAR(36) NOT NULL,
    amount DECIMAL(10, 2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    expense_date DATE NOT NULL,
    description VARCHAR(255) NOT NULL,
    receipt_url VARCHAR(500) NULL,
    logged_by VARCHAR(36) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_exp_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE,
    CONSTRAINT fk_exp_elderly FOREIGN KEY (elderly_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_exp_cat FOREIGN KEY (category_id) REFERENCES expense_categories(id) ON DELETE RESTRICT,
    CONSTRAINT fk_exp_logger FOREIGN KEY (logged_by) REFERENCES users(id) ON DELETE RESTRICT,
    INDEX idx_exp_family_date (family_id, expense_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 10. REAL-TIME FAMILY COMMUNICATION
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS conversations;
CREATE TABLE conversations (
    id VARCHAR(36) PRIMARY KEY,
    family_id VARCHAR(36) NOT NULL,
    title VARCHAR(120) NULL,
    is_group BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_conv_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS conversation_members;
CREATE TABLE conversation_members (
    id VARCHAR(36) PRIMARY KEY,
    conversation_id VARCHAR(36) NOT NULL,
    user_id VARCHAR(36) NOT NULL,
    joined_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_read_at TIMESTAMP NULL,
    CONSTRAINT fk_cm_conv FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE,
    CONSTRAINT fk_cm_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    UNIQUE KEY uk_conv_member (conversation_id, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS messages;
CREATE TABLE messages (
    id VARCHAR(36) PRIMARY KEY,
    conversation_id VARCHAR(36) NOT NULL,
    sender_id VARCHAR(36) NOT NULL,
    message_text TEXT NULL,
    attachment_url VARCHAR(500) NULL,
    message_type ENUM('text', 'image', 'alert', 'audio') NOT NULL DEFAULT 'text',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_msg_conv FOREIGN KEY (conversation_id) REFERENCES conversations(id) ON DELETE CASCADE,
    CONSTRAINT fk_msg_sender FOREIGN KEY (sender_id) REFERENCES users(id) ON DELETE RESTRICT,
    INDEX idx_msg_conv_time (conversation_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 11. NOTIFICATIONS & FCM DELIVERY
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS notifications;
CREATE TABLE notifications (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NOT NULL,
    family_id VARCHAR(36) NULL,
    title VARCHAR(160) NOT NULL,
    body TEXT NOT NULL,
    category ENUM('medicine', 'sos', 'appointment', 'task', 'checkin', 'marketplace', 'family_chat', 'general') NOT NULL,
    payload_json JSON NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notif_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_notif_family FOREIGN KEY (family_id) REFERENCES family_circles(id) ON DELETE SET NULL,
    INDEX idx_notif_user_read (user_id, is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS notification_preferences;
CREATE TABLE notification_preferences (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) UNIQUE NOT NULL,
    allow_medicine_alerts BOOLEAN NOT NULL DEFAULT TRUE,
    allow_sos_alerts BOOLEAN NOT NULL DEFAULT TRUE,
    allow_task_reminders BOOLEAN NOT NULL DEFAULT TRUE,
    allow_chat_notifications BOOLEAN NOT NULL DEFAULT TRUE,
    quiet_hours_start TIME NULL,
    quiet_hours_end TIME NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_pref_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS notification_delivery_logs;
CREATE TABLE notification_delivery_logs (
    id VARCHAR(36) PRIMARY KEY,
    notification_id VARCHAR(36) NOT NULL,
    device_id VARCHAR(36) NULL,
    channel ENUM('fcm', 'sms', 'local') NOT NULL DEFAULT 'fcm',
    status ENUM('sent', 'delivered', 'failed') NOT NULL DEFAULT 'sent',
    error_message TEXT NULL,
    sent_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_deliv_notif FOREIGN KEY (notification_id) REFERENCES notifications(id) ON DELETE CASCADE,
    CONSTRAINT fk_deliv_dev FOREIGN KEY (device_id) REFERENCES devices(id) ON DELETE SET NULL,
    INDEX idx_deliv_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- ----------------------------------------------------------------------------
-- 12. ADMIN, AUDITING & PLATFORM SETTINGS
-- ----------------------------------------------------------------------------

DROP TABLE IF EXISTS admin_users;
CREATE TABLE admin_users (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) UNIQUE NOT NULL,
    permissions JSON NOT NULL, -- e.g. ["manage_users", "approve_caregivers", "view_audit_logs"]
    is_superadmin BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_adm_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS audit_logs;
CREATE TABLE audit_logs (
    id VARCHAR(36) PRIMARY KEY,
    user_id VARCHAR(36) NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(80) NOT NULL,
    entity_id VARCHAR(36) NULL,
    ip_address VARCHAR(45) NULL,
    details_json JSON NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_audit_action (action),
    INDEX idx_audit_time (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

DROP TABLE IF EXISTS platform_settings;
CREATE TABLE platform_settings (
    id VARCHAR(36) PRIMARY KEY,
    setting_key VARCHAR(80) UNIQUE NOT NULL,
    setting_value TEXT NOT NULL,
    description VARCHAR(255) NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

SET FOREIGN_KEY_CHECKS = 1;
