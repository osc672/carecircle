const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const { v4: uuidv4 } = require('uuid');
const { query, transaction } = require('../config/database');
const { success, error } = require('../utils/apiResponse');
const { JWT_SECRET } = require('../middleware/auth');

const REFRESH_SECRET = process.env.JWT_REFRESH_SECRET || 'carecircle_super_refresh_jwt_key_2026';

/**
 * Register a new user (Senior Citizen, Family Member, Caregiver, or Admin)
 */
async function register(req, res) {
  try {
    const {
      full_name,
      email,
      phone_number,
      password,
      role = 'family_member',
      date_of_birth,
      gender,
      blood_group,
      preferred_language = 'en',
      timezone = 'Asia/Kolkata',
      senior_mode_enabled = false
    } = req.body;

    const trimmedPhone = phone_number ? String(phone_number).trim() : '';
    const phoneDigits = trimmedPhone.replace(/\D/g, '');
    const userEmail = (email && String(email).trim()) ? String(email).trim().toLowerCase() : `user_${phoneDigits || Date.now()}@carecircle.app`;

    if (!full_name || (!trimmedPhone && !email) || !password) {
      return error(res, 'Full name, phone or email, and password are required', 400);
    }

    // Check duplicate email or phone
    const existing = await query(
      'SELECT id, email, phone_number FROM users WHERE email = ? OR phone_number = ?',
      [userEmail, trimmedPhone]
    );

    if (existing.length > 0) {
      if (existing.some(u => u.email === userEmail)) {
        return error(res, 'An account with this email already exists', 409);
      }
      return error(res, 'An account with this phone number already exists', 409);
    }

    const salt = await bcrypt.genSalt(10);
    const password_hash = await bcrypt.hash(password, salt);
    const userId = uuidv4();
    const isSenior = Boolean(senior_mode_enabled || role === 'senior');

    await query(
      `INSERT INTO users (
        id, full_name, email, phone_number, password_hash, role,
        date_of_birth, gender, blood_group, preferred_language, timezone,
        senior_mode_enabled, is_active, is_verified
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE, TRUE)`,
      [
        userId,
        full_name,
        userEmail,
        trimmedPhone || `+91${phoneDigits}`,
        password_hash,
        role,
        date_of_birth || null,
        gender || null,
        blood_group || null,
        preferred_language,
        timezone,
        isSenior
      ]
    );

    // Generate JWT tokens
    const accessToken = jwt.sign({ userId, role }, JWT_SECRET, { expiresIn: '15d' });
    const refreshToken = jwt.sign({ userId }, REFRESH_SECRET, { expiresIn: '60d' });

    // Store session
    await query(
      `INSERT INTO user_sessions (id, user_id, refresh_token_hash, expires_at)
       VALUES (?, ?, ?, DATE_ADD(NOW(), INTERVAL 60 DAY))`,
      [uuidv4(), userId, refreshToken]
    );

    return success(res, {
      user: {
        id: userId,
        full_name,
        email: userEmail,
        phone_number: trimmedPhone || `+91${phoneDigits}`,
        role,
        preferred_language,
        senior_mode_enabled: isSenior
      },
      tokens: {
        accessToken,
        refreshToken
      }
    }, 'Account registered successfully', 201);
  } catch (err) {
    console.error('[Register Error]', err);
    return error(res, 'Registration failed', 500, err.message);
  }
}

/**
 * Login with Email/Phone and Password
 */
async function login(req, res) {
  try {
    const { login_id, password } = req.body; // login_id can be email or phone

    if (!login_id || !password) {
      return error(res, 'Login ID (email/phone) and password are required', 400);
    }

    const trimmedId = String(login_id).trim();
    const phoneDigits = trimmedId.replace(/\D/g, '');

    let users = await query(
      `SELECT * FROM users WHERE email = ? OR phone_number = ?`,
      [trimmedId.toLowerCase(), trimmedId]
    );

    if (users.length === 0 && phoneDigits.length >= 7) {
      // Suffix match for 10-digit mobile number
      users = await query(
        `SELECT * FROM users WHERE phone_number LIKE ? OR REPLACE(REPLACE(phone_number, '+', ''), ' ', '') LIKE ?`,
        [`%${phoneDigits.slice(-10)}%`, `%${phoneDigits.slice(-10)}%`]
      );
    }

    if (users.length === 0) {
      return error(res, 'Invalid credentials', 401);
    }

    const user = users[0];
    if (!user.is_active) {
      return error(res, 'Account deactivated. Please contact support.', 403);
    }

    const isMatch = await bcrypt.compare(password, user.password_hash);
    if (!isMatch) {
      return error(res, 'Invalid credentials', 401);
    }

    const accessToken = jwt.sign({ userId: user.id, role: user.role }, JWT_SECRET, { expiresIn: '15d' });
    const refreshToken = jwt.sign({ userId: user.id }, REFRESH_SECRET, { expiresIn: '60d' });

    // Save session
    await query(
      `INSERT INTO user_sessions (id, user_id, refresh_token_hash, expires_at)
       VALUES (?, ?, ?, DATE_ADD(NOW(), INTERVAL 60 DAY))`,
      [uuidv4(), user.id, refreshToken]
    );

    // Fetch primary family circle if exists
    const families = await query(
      `SELECT fc.id, fc.name, fc.invite_code, fm.role AS family_role, fm.is_primary_elderly
       FROM family_members fm
       JOIN family_circles fc ON fc.id = fm.family_id
       WHERE fm.user_id = ? AND fm.status = 'active'
       LIMIT 1`,
      [user.id]
    );

    delete user.password_hash;
    user.senior_mode_enabled = Boolean(user.senior_mode_enabled == 1 || user.senior_mode_enabled === true || user.role === 'senior');
    user.is_active = Boolean(user.is_active);
    user.is_verified = Boolean(user.is_verified);

    let familyData = null;
    if (families.length > 0) {
      familyData = {
        id: families[0].id,
        name: families[0].name,
        invite_code: families[0].invite_code,
        family_role: families[0].family_role,
        is_primary_elderly: Boolean(families[0].is_primary_elderly)
      };
    }

    return success(res, {
      user,
      family: familyData,
      tokens: {
        accessToken,
        refreshToken
      }
    }, 'Login successful');
  } catch (err) {
    console.error('[Login Error]', err);
    return error(res, 'Login failed', 500, err.message);
  }
}

/**
 * Refresh Access Token
 */
async function refreshToken(req, res) {
  try {
    const { refreshToken: token } = req.body;
    if (!token) return error(res, 'Refresh token required', 400);

    const decoded = jwt.verify(token, REFRESH_SECRET);
    const sessions = await query(
      `SELECT * FROM user_sessions WHERE user_id = ? AND refresh_token_hash = ? AND is_revoked = FALSE AND expires_at > NOW()`,
      [decoded.userId, token]
    );

    if (sessions.length === 0) {
      return error(res, 'Invalid or expired session', 401);
    }

    const [user] = await query('SELECT id, role, is_active FROM users WHERE id = ?', [decoded.userId]);
    if (!user || !user.is_active) {
      return error(res, 'User no longer active', 403);
    }

    const newAccessToken = jwt.sign({ userId: user.id, role: user.role }, JWT_SECRET, { expiresIn: '15d' });
    return success(res, { accessToken: newAccessToken }, 'Token refreshed');
  } catch (err) {
    return error(res, 'Invalid refresh token', 401);
  }
}

/**
 * Get Current User Profile
 */
async function getProfile(req, res) {
  try {
    const user = req.user;
    user.senior_mode_enabled = Boolean(user.senior_mode_enabled == 1 || user.senior_mode_enabled === true || user.role === 'senior');
    user.is_active = Boolean(user.is_active);

    // Also fetch user's family circles
    const families = await query(
      `SELECT fc.id, fc.name, fc.invite_code, fc.avatar_url, fm.role AS member_role, fm.relationship
       FROM family_members fm
       JOIN family_circles fc ON fc.id = fm.family_id
       WHERE fm.user_id = ? AND fm.status = 'active'`,
      [user.id]
    );

    return success(res, {
      user,
      families
    });
  } catch (err) {
    return error(res, 'Failed to fetch profile', 500, err.message);
  }
}

/**
 * Update Profile
 */
async function updateProfile(req, res) {
  try {
    const { full_name, profile_image_url, preferred_language, senior_mode_enabled, blood_group } = req.body;
    await query(
      `UPDATE users 
       SET full_name = COALESCE(?, full_name),
           profile_image_url = COALESCE(?, profile_image_url),
           preferred_language = COALESCE(?, preferred_language),
           senior_mode_enabled = COALESCE(?, senior_mode_enabled),
           blood_group = COALESCE(?, blood_group)
       WHERE id = ?`,
      [full_name, profile_image_url, preferred_language, senior_mode_enabled, blood_group, req.user.id]
    );

    const updated = await query('SELECT * FROM users WHERE id = ?', [req.user.id]);
    delete updated[0].password_hash;
    return success(res, updated[0], 'Profile updated');
  } catch (err) {
    return error(res, 'Profile update failed', 500, err.message);
  }
}

/**
 * Logout
 */
async function logout(req, res) {
  try {
    const { refreshToken: token } = req.body;
    if (token) {
      await query('UPDATE user_sessions SET is_revoked = TRUE WHERE refresh_token_hash = ?', [token]);
    }
    return success(res, null, 'Logged out successfully');
  } catch (err) {
    return error(res, 'Logout failed', 500);
  }
}

module.exports = {
  register,
  login,
  refreshToken,
  getProfile,
  updateProfile,
  logout
};
