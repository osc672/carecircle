const bcrypt = require('bcryptjs');
const { query } = require('../src/config/database');

async function updatePasswords() {
  const hash = await bcrypt.hash('Password@123', 10);
  await query('UPDATE users SET password_hash = ?', [hash]);
  console.log('✅ All test user accounts updated with Password@123!');
  process.exit(0);
}

updatePasswords().catch(err => {
  console.error(err);
  process.exit(1);
});
