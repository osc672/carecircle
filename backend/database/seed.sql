-- ============================================================================
-- CareCircle - Database Seed Script
-- Realistic Multi-role Seed Data for Family Workflow & Testing
-- Passwords for all seeded users: Password@123
-- Hash: $2b$10$yPkWQk7qZ2K1vO4zV1i0feBwQ0aZlmx1m6pUf9g3qZ1fK9G3wG3/m
-- ============================================================================

-- Multi-role Seed Data
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------------------------------------------------------
-- 1. USERS
-- ----------------------------------------------------------------------------

-- Admin User
INSERT INTO users (id, full_name, email, phone_number, password_hash, role, profile_image_url, preferred_language, timezone, is_active, is_verified)
VALUES (
    'u-admin-001',
    'CareCircle System Admin',
    'admin@carecircle.app',
    '+919800000001',
    '$2b$10$9twYfRpmbv2jUER9/loGSuvEQzNDQJmcWFmGTwAukFfDhAYGRespu', -- Password@123
    'admin',
    'https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=256&q=80',
    'en',
    'Asia/Kolkata',
    TRUE,
    TRUE
);

-- Grandmother (Senior Citizen)
INSERT INTO users (id, full_name, email, phone_number, password_hash, role, profile_image_url, date_of_birth, gender, blood_group, preferred_language, timezone, senior_mode_enabled, is_active, is_verified)
VALUES (
    'u-senior-001',
    'Lakshmi Devi Sharma',
    'lakshmi.sharma@example.com',
    '+919800000002',
    '$2b$10$9twYfRpmbv2jUER9/loGSuvEQzNDQJmcWFmGTwAukFfDhAYGRespu', -- Password@123
    'senior',
    'https://images.unsplash.com/photo-1581579438747-1dc8d17bbce4?auto=format&fit=crop&w=256&q=80',
    '1948-08-15',
    'female',
    'B+',
    'te', -- Telugu preferred
    'Asia/Kolkata',
    TRUE,
    TRUE,
    TRUE
);

-- Grandson (Family Member / Family Admin)
INSERT INTO users (id, full_name, email, phone_number, password_hash, role, profile_image_url, date_of_birth, gender, blood_group, preferred_language, timezone, senior_mode_enabled, is_active, is_verified)
VALUES (
    'u-family-001',
    'Rahul Sharma',
    'rahul.sharma@example.com',
    '+919800000003',
    '$2b$10$9twYfRpmbv2jUER9/loGSuvEQzNDQJmcWFmGTwAukFfDhAYGRespu', -- Password@123
    'family_member',
    'https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?auto=format&fit=crop&w=256&q=80',
    '1996-03-22',
    'male',
    'O+',
    'en',
    'Asia/Kolkata',
    FALSE,
    TRUE,
    TRUE
);

-- Caregiver (Professional Home Nurse)
INSERT INTO users (id, full_name, email, phone_number, password_hash, role, profile_image_url, date_of_birth, gender, blood_group, preferred_language, timezone, senior_mode_enabled, is_active, is_verified)
VALUES (
    'u-caregiver-001',
    'Anitha Reddy',
    'anitha.reddy@example.com',
    '+919800000004',
    '$2b$10$9twYfRpmbv2jUER9/loGSuvEQzNDQJmcWFmGTwAukFfDhAYGRespu', -- Password@123
    'caregiver',
    'https://images.unsplash.com/photo-1594824813511-209214e9f50e?auto=format&fit=crop&w=256&q=80',
    '1991-07-10',
    'female',
    'A+',
    'te',
    'Asia/Kolkata',
    FALSE,
    TRUE,
    TRUE
);

-- ----------------------------------------------------------------------------
-- 2. FAMILY CIRCLE & MEMBERS
-- ----------------------------------------------------------------------------

INSERT INTO family_circles (id, name, description, avatar_url, invite_code, created_by, is_active)
VALUES (
    'fc-sharma-001',
    'Sharma Parivar',
    'Family circle for taking care of Grandmother Lakshmi Devi',
    'https://images.unsplash.com/photo-1511895426328-dc8714191300?auto=format&fit=crop&w=500&q=80',
    'SHARMA99',
    'u-family-001',
    TRUE
);

INSERT INTO family_members (id, family_id, user_id, relationship, role, is_primary_elderly, status)
VALUES 
    ('fm-001', 'fc-sharma-001', 'u-family-001', 'Grandson', 'admin', FALSE, 'active'),
    ('fm-002', 'fc-sharma-001', 'u-senior-001', 'Grandmother', 'elderly', TRUE, 'active'),
    ('fm-003', 'fc-sharma-001', 'u-caregiver-001', 'Home Nurse', 'caregiver', FALSE, 'active');

INSERT INTO family_permissions (id, family_id, user_id, can_manage_medicines, can_view_health, can_manage_appointments, can_receive_sos, can_manage_finances)
VALUES 
    ('fp-001', 'fc-sharma-001', 'u-family-001', TRUE, TRUE, TRUE, TRUE, TRUE),
    ('fp-002', 'fc-sharma-001', 'u-senior-001', TRUE, TRUE, TRUE, TRUE, FALSE),
    ('fp-003', 'fc-sharma-001', 'u-caregiver-001', TRUE, TRUE, TRUE, TRUE, FALSE);

-- ----------------------------------------------------------------------------
-- 3. MEDICINES, SCHEDULES & STOCK
-- ----------------------------------------------------------------------------

-- Medicine 1: Metformin (Diabetes)
INSERT INTO medicines (id, family_id, elderly_id, name, dosage, medicine_type, instructions, prescribing_doctor, image_url, start_date, frequency, before_after_food, color_code, is_active)
VALUES (
    'med-001',
    'fc-sharma-001',
    'u-senior-001',
    'Metformin 500mg',
    '1 Tablet',
    'tablet',
    'Take with food to avoid stomach upset',
    'Dr. K. S. Rao',
    'https://images.unsplash.com/photo-1584308666744-24d5c474f2ae?auto=format&fit=crop&w=256&q=80',
    CURDATE() - INTERVAL 30 DAY,
    'daily',
    'after_food',
    '#7134B5',
    TRUE
);

INSERT INTO medicine_schedules (id, medicine_id, reminder_time, dose_quantity, time_of_day, is_active)
VALUES 
    ('ms-001', 'med-001', '08:30:00', '1', 'morning', TRUE),
    ('ms-002', 'med-001', '20:30:00', '1', 'night', TRUE);

INSERT INTO medicine_stock (id, medicine_id, current_stock, low_stock_threshold, unit, daily_consumption, last_refill_date)
VALUES ('mst-001', 'med-001', 18, 10, 'tablets', 2, CURDATE() - INTERVAL 10 DAY);

-- Medicine 2: Telmisartan 40mg (Blood Pressure)
INSERT INTO medicines (id, family_id, elderly_id, name, dosage, medicine_type, instructions, prescribing_doctor, image_url, start_date, frequency, before_after_food, color_code, is_active)
VALUES (
    'med-002',
    'fc-sharma-001',
    'u-senior-001',
    'Telmisartan 40mg',
    '1 Tablet',
    'tablet',
    'Take early morning with water',
    'Dr. K. S. Rao',
    'https://images.unsplash.com/photo-1471864190281-a93a3070b6de?auto=format&fit=crop&w=256&q=80',
    CURDATE() - INTERVAL 60 DAY,
    'daily',
    'before_food',
    '#2563EB',
    TRUE
);

INSERT INTO medicine_schedules (id, medicine_id, reminder_time, dose_quantity, time_of_day, is_active)
VALUES ('ms-003', 'med-002', '08:00:00', '1', 'morning', TRUE);

INSERT INTO medicine_stock (id, medicine_id, current_stock, low_stock_threshold, unit, daily_consumption, last_refill_date)
VALUES ('mst-002', 'med-002', 8, 10, 'tablets', 1, CURDATE() - INTERVAL 25 DAY);

-- Medicine 3: Calcium & Vitamin D3
INSERT INTO medicines (id, family_id, elderly_id, name, dosage, medicine_type, instructions, prescribing_doctor, image_url, start_date, frequency, before_after_food, color_code, is_active)
VALUES (
    'med-003',
    'fc-sharma-001',
    'u-senior-001',
    'Shelcal 500 (Calcium + D3)',
    '1 Tablet',
    'tablet',
    'Take after afternoon lunch',
    'Dr. Sunita Varma',
    'https://images.unsplash.com/photo-1550572017-edd951b55104?auto=format&fit=crop&w=256&q=80',
    CURDATE() - INTERVAL 45 DAY,
    'daily',
    'after_food',
    '#059669',
    TRUE
);

INSERT INTO medicine_schedules (id, medicine_id, reminder_time, dose_quantity, time_of_day, is_active)
VALUES ('ms-004', 'med-003', '13:30:00', '1', 'afternoon', TRUE);

INSERT INTO medicine_stock (id, medicine_id, current_stock, low_stock_threshold, unit, daily_consumption, last_refill_date)
VALUES ('mst-003', 'med-003', 24, 8, 'tablets', 1, CURDATE() - INTERVAL 6 DAY);

-- Sample logs for today
INSERT INTO medicine_logs (id, medicine_id, schedule_id, elderly_id, scheduled_for, taken_at, status, confirmed_by, notes)
VALUES 
    ('mlog-001', 'med-002', 'ms-003', 'u-senior-001', CONCAT(CURDATE(), ' 08:00:00'), CONCAT(CURDATE(), ' 08:05:12'), 'taken', 'u-senior-001', 'Taken on time'),
    ('mlog-002', 'med-001', 'ms-001', 'u-senior-001', CONCAT(CURDATE(), ' 08:30:00'), CONCAT(CURDATE(), ' 08:35:00'), 'taken', 'u-senior-001', 'Taken after breakfast'),
    ('mlog-003', 'med-003', 'ms-004', 'u-senior-001', CONCAT(CURDATE(), ' 13:30:00'), NULL, 'pending', NULL, 'Pending confirmation');

-- ----------------------------------------------------------------------------
-- 4. EMERGENCY CONTACTS & PREFERENCES
-- ----------------------------------------------------------------------------

INSERT INTO emergency_contacts (id, family_id, elderly_id, name, relationship, phone_number, is_primary, priority_order)
VALUES 
    ('ec-001', 'fc-sharma-001', 'u-senior-001', 'Rahul Sharma', 'Grandson', '+919800000003', TRUE, 1),
    ('ec-002', 'fc-sharma-001', 'u-senior-001', 'Anitha Reddy', 'Nurse', '+919800000004', FALSE, 2),
    ('ec-003', 'fc-sharma-001', 'u-senior-001', 'Apollo Hospital Emergency', 'Hospital', '+914023607777', FALSE, 3);

-- ----------------------------------------------------------------------------
-- 5. HEALTH METRICS
-- ----------------------------------------------------------------------------

INSERT INTO health_records (id, family_id, elderly_id, metric_type, metric_value, secondary_value, unit, meal_context, notes, source, recorded_at)
VALUES 
    ('hr-001', 'fc-sharma-001', 'u-senior-001', 'blood_pressure_systolic', 128.0, 82.0, 'mmHg', NULL, 'Morning resting BP', 'manual', CONCAT(CURDATE(), ' 08:15:00')),
    ('hr-002', 'fc-sharma-001', 'u-senior-001', 'blood_glucose', 112.0, NULL, 'mg/dL', 'fasting', 'Fasting blood sugar test', 'manual', CONCAT(CURDATE(), ' 07:45:00')),
    ('hr-003', 'fc-sharma-001', 'u-senior-001', 'heart_rate', 74.0, NULL, 'bpm', NULL, 'Resting heart rate', 'health_connect', CONCAT(CURDATE(), ' 08:15:00')),
    ('hr-004', 'fc-sharma-001', 'u-senior-001', 'spo2', 98.0, NULL, '%', NULL, 'Normal oxygen saturation', 'health_connect', CONCAT(CURDATE(), ' 08:15:00')),
    ('hr-005', 'fc-sharma-001', 'u-senior-001', 'weight', 63.5, NULL, 'kg', NULL, 'Weekly check', 'manual', CONCAT(CURDATE() - INTERVAL 1 DAY, ' 09:00:00')),
    ('hr-006', 'fc-sharma-001', 'u-senior-001', 'sleep_hours', 7.5, NULL, 'hours', NULL, 'Deep peaceful sleep', 'health_connect', CONCAT(CURDATE(), ' 06:30:00')),
    ('hr-007', 'fc-sharma-001', 'u-senior-001', 'steps', 3240.0, NULL, 'steps', NULL, 'Morning garden walk', 'health_connect', CONCAT(CURDATE(), ' 12:00:00'));

-- ----------------------------------------------------------------------------
-- 6. DOCTORS & APPOINTMENTS
-- ----------------------------------------------------------------------------

INSERT INTO doctors (id, family_id, name, specialization, clinic_hospital, phone, email, address, notes)
VALUES 
    ('doc-001', 'fc-sharma-001', 'Dr. K. S. Rao, MD, DM', 'Cardiologist', 'Apollo Hospitals, Jubilee Hills', '+914023607777', 'dr.ksrao@apollo.com', 'Road No. 72, Jubilee Hills, Hyderabad', 'Senior consulting cardiologist');

INSERT INTO appointments (id, family_id, elderly_id, doctor_id, doctor_name, specialization, clinic_hospital, appointment_date, reason, status, notes)
VALUES 
    ('apt-001', 'fc-sharma-001', 'u-senior-001', 'doc-001', 'Dr. K. S. Rao, MD, DM', 'Cardiologist', 'Apollo Hospitals', DATE_ADD(CURDATE(), INTERVAL 4 DAY) + INTERVAL 11 HOUR, 'Quarterly Cardiac Followup and ECG review', 'scheduled', 'Carry past 3 months BP log and recent blood reports');

-- ----------------------------------------------------------------------------
-- 7. DAILY CARE TASKS & CHECK-IN
-- ----------------------------------------------------------------------------

INSERT INTO daily_tasks (id, family_id, elderly_id, title, description, category, scheduled_time, is_recurring, created_by)
VALUES 
    ('dt-001', 'fc-sharma-001', 'u-senior-001', 'Morning Garden Walk', 'Gentle 20-minute walking in apartment garden', 'walking', '07:00:00', TRUE, 'u-family-001'),
    ('dt-002', 'fc-sharma-001', 'u-senior-001', 'Healthy Breakfast', 'Idli / Oats with warm almond milk', 'breakfast', '08:15:00', TRUE, 'u-family-001'),
    ('dt-003', 'fc-sharma-001', 'u-senior-001', 'Joint Mobility Exercises', 'Physiotherapy knee and ankle stretches', 'exercise', '11:00:00', TRUE, 'u-caregiver-001'),
    ('dt-004', 'fc-sharma-001', 'u-senior-001', 'Evening Hydration & Herbal Tea', 'Warm chamomile or tulsi water', 'water', '17:00:00', TRUE, 'u-family-001');

INSERT INTO task_assignments (id, task_id, assigned_to, target_date, status, completed_at, completed_by, notes)
VALUES 
    ('ta-001', 'dt-001', 'u-senior-001', CURDATE(), 'completed', CONCAT(CURDATE(), ' 07:30:00'), 'u-senior-001', 'Completed 15 mins walk'),
    ('ta-002', 'dt-002', 'u-senior-001', CURDATE(), 'completed', CONCAT(CURDATE(), ' 08:40:00'), 'u-caregiver-001', 'Had idli and warm milk'),
    ('ta-003', 'dt-003', 'u-caregiver-001', CURDATE(), 'pending', NULL, NULL, NULL);

-- Daily Safety Checkin
INSERT INTO daily_checkins (id, family_id, elderly_id, status, notes, checkin_time)
VALUES ('dck-001', 'fc-sharma-001', 'u-senior-001', 'good', 'Feeling energetic today. Slept well and took my morning medicine.', CONCAT(CURDATE(), ' 09:00:00'));

-- ----------------------------------------------------------------------------
-- 8. CAREGIVER MARKETPLACE
-- ----------------------------------------------------------------------------

INSERT INTO service_categories (id, name, description, icon_name, is_active)
VALUES 
    ('cat-001', 'Home Nursing', 'Registered nurses for post-operative care, injections & vitals monitoring', 'HeartPulse', TRUE),
    ('cat-002', 'Elderly Companion', 'Assistance with daily living, mobility, reading & companion visits', 'Users', TRUE),
    ('cat-003', 'Physiotherapy', 'Certified physiotherapists for pain relief, mobility & rehabilitation', 'Activity', TRUE),
    ('cat-004', 'Doctor Home Visit', 'General Physician home checkups & consultations', 'Stethoscope', TRUE),
    ('cat-005', 'Home Blood Tests & Labs', 'NABL accredited sample collection at your doorstep', 'FlaskConical', TRUE);

INSERT INTO services (id, category_id, name, description, base_price, unit, is_active)
VALUES 
    ('srv-001', 'cat-001', '12-Hour Daily Nurse Care', 'Comprehensive vital check, medicine administration, and hygiene assistance', 1800.00, 'shift_12h', TRUE),
    ('srv-002', 'cat-001', 'Injection & Dressing Visit', 'Single visit for insulin/IV administration or wound dressing', 450.00, 'visit', TRUE),
    ('srv-003', 'cat-003', 'Geriatric Physiotherapy Session', '45-minute mobility and joint rehabilitation session', 800.00, 'session', TRUE),
    ('srv-004', 'cat-002', 'Elderly Day Companion', 'Friendly companion for walking, conversations and grocery supervision', 1200.00, 'day', TRUE);

INSERT INTO caregivers (id, user_id, title, bio, service_category_id, experience_years, service_area, hourly_rate, daily_rate, verification_status, rating_average, total_reviews, is_available)
VALUES (
    'cg-001',
    'u-caregiver-001',
    'Certified Geriatric Critical Care Nurse',
    'Over 8 years experience caring for senior citizens with dementia, diabetes, and mobility issues. Fluent in Telugu, Hindi, and English.',
    'cat-001',
    8,
    'Hyderabad - Banjara Hills, Jubilee Hills, Madhapur, Gachibowli',
    250.00,
    1800.00,
    'approved',
    4.95,
    38,
    TRUE
);

-- ----------------------------------------------------------------------------
-- 9. EXPENSE MANAGEMENT
-- ----------------------------------------------------------------------------

INSERT INTO expense_categories (id, name, icon)
VALUES 
    ('ecat-001', 'Medicines & Pharmacy', 'Pill'),
    ('ecat-002', 'Doctor & Consultations', 'Stethoscope'),
    ('ecat-003', 'Caregiver & Nurse Fees', 'HandHelping'),
    ('ecat-004', 'Diagnostic Lab Tests', 'FlaskConical'),
    ('ecat-005', 'Medical Equipment & Nutrition', 'ShoppingBag');

INSERT INTO expenses (id, family_id, elderly_id, category_id, amount, currency, expense_date, description, logged_by)
VALUES 
    ('exp-001', 'fc-sharma-001', 'u-senior-001', 'ecat-001', 1450.00, 'INR', CURDATE() - INTERVAL 10 DAY, 'Monthly Metformin and Telmisartan refill from MedPlus', 'u-family-001'),
    ('exp-002', 'fc-sharma-001', 'u-senior-001', 'ecat-004', 1800.00, 'INR', CURDATE() - INTERVAL 15 DAY, 'Thyroid and Lipid Profile diagnostic test at Vijaya Diagnostic', 'u-family-001');

-- ----------------------------------------------------------------------------
-- 10. REAL-TIME CHAT & NOTIFICATIONS
-- ----------------------------------------------------------------------------

INSERT INTO conversations (id, family_id, title, is_group)
VALUES ('conv-001', 'fc-sharma-001', 'Sharma Family Circle Chat', TRUE);

INSERT INTO conversation_members (id, conversation_id, user_id)
VALUES 
    ('cm-001', 'conv-001', 'u-family-001'),
    ('cm-002', 'conv-001', 'u-senior-001'),
    ('cm-003', 'conv-001', 'u-caregiver-001');

INSERT INTO messages (id, conversation_id, sender_id, message_text, message_type, created_at)
VALUES 
    ('msg-001', 'conv-001', 'u-family-001', 'Good morning Dadi! Have you taken your breakfast and medicine?', 'text', CONCAT(CURDATE(), ' 08:20:00')),
    ('msg-002', 'conv-001', 'u-senior-001', 'Good morning Rahul! Yes, Anitha came and gave me idli and medicines.', 'text', CONCAT(CURDATE(), ' 08:38:00')),
    ('msg-003', 'conv-001', 'u-caregiver-001', 'BP was normal at 128/82. Dadi is feeling energetic!', 'text', CONCAT(CURDATE(), ' 08:40:00'));

-- Notification Preferences
INSERT INTO notification_preferences (id, user_id, allow_medicine_alerts, allow_sos_alerts, allow_task_reminders, allow_chat_notifications)
VALUES 
    ('np-001', 'u-family-001', TRUE, TRUE, TRUE, TRUE),
    ('np-002', 'u-senior-001', TRUE, TRUE, TRUE, TRUE),
    ('np-003', 'u-caregiver-001', TRUE, TRUE, TRUE, TRUE);

-- Platform Settings
INSERT INTO platform_settings (id, setting_key, setting_value, description)
VALUES 
    ('ps-001', 'medicine_grace_period_mins', '30', 'Minutes after scheduled medicine time before notifying family members of delay'),
    ('ps-002', 'daily_checkin_cutoff_time', '11:00:00', 'Time of day by which elderly checkin should be received'),
    ('ps-003', 'sms_provider_enabled', 'false', 'Enable emergency SMS fallback for SOS notifications');

SET FOREIGN_KEY_CHECKS = 1;
