const jwt = require('jsonwebtoken');
const { query } = require('../config/database');
const { error } = require('../utils/apiResponse');

const JWT_SECRET = process.env.JWT_SECRET || 'carecircle_super_secret_jwt_key_2026';

/**
 * Verify JWT Access Token Middleware
 */
async function authenticate(req, res, next) {
  try {
    const authHeader = req.headers.authorization;
    if (!authHeader || !authHeader.startsWith('Bearer ')) {
      return error(res, 'Authentication token missing or invalid format', 401);
    }

    const token = authHeader.split(' ')[1];
    const decoded = jwt.verify(token, JWT_SECRET);

    // Retrieve fresh user from DB
    const users = await query(
      'SELECT id, full_name, email, phone_number, role, profile_image_url, preferred_language, timezone, senior_mode_enabled, is_active FROM users WHERE id = ?',
      [decoded.userId]
    );

    if (users.length === 0) {
      return error(res, 'User account no longer exists', 401);
    }

    const user = users[0];
    if (!user.is_active) {
      return error(res, 'Account has been deactivated. Please contact support.', 403);
    }

    user.senior_mode_enabled = Boolean(user.senior_mode_enabled == 1 || user.senior_mode_enabled === true || user.role === 'senior');
    user.is_active = Boolean(user.is_active);

    req.user = user;
    next();
  } catch (err) {
    if (err.name === 'TokenExpiredError') {
      return error(res, 'Token has expired. Please refresh your session.', 401, { code: 'TOKEN_EXPIRED' });
    }
    return error(res, 'Invalid authentication token', 401);
  }
}

module.exports = {
  authenticate,
  JWT_SECRET
};
