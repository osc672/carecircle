const { query } = require('../src/config/database');
const bcrypt = require('bcryptjs');

async function seedDrRamesh() {
  try {
    const hash = await bcrypt.hash('Password@123', 10);
    // 1. Insert user
    await query(`
      INSERT IGNORE INTO users (id, full_name, email, phone_number, password_hash, role, preferred_language, is_active, is_verified)
      VALUES ('u-caregiver-002', 'Dr. Ramesh Naidu, BPT', 'ramesh.naidu@example.com', '+919800000005', ?, 'caregiver', 'en', TRUE, TRUE)
    `, [hash]);

    // 2. Insert caregiver with pending verification
    await query(`
      INSERT INTO caregivers (id, user_id, title, bio, service_category_id, experience_years, service_area, hourly_rate, daily_rate, verification_status, rating_average, total_reviews, is_available)
      VALUES ('cg-002', 'u-caregiver-002', 'Senior Geriatric Physiotherapist', 'Certified physiotherapist specializing in post-stroke and mobility recovery.', 'cat-003', 6, 'Secunderabad & Tarnaka', 400.00, 2200.00, 'pending', 5.0, 0, TRUE)
      ON DUPLICATE KEY UPDATE verification_status = 'pending'
    `);

    console.log('✅ Dr. Ramesh Naidu inserted with status: pending');
    process.exit(0);
  } catch (err) {
    console.error(err);
    process.exit(1);
  }
}

seedDrRamesh();
