const { v4: uuidv4 } = require('uuid');
const { query } = require('../config/database');
const { success, error } = require('../utils/apiResponse');

/**
 * Register or Update Android/iOS FCM Device Token
 */
async function registerDevice(req, res) {
  try {
    const { fcm_token, device_type = 'android', model, os_version } = req.body;
    if (!fcm_token) return error(res, 'fcm_token is required', 400);

    // Check if token already exists
    const existing = await query('SELECT id FROM devices WHERE fcm_token = ?', [fcm_token]);

    if (existing.length > 0) {
      await query(
        `UPDATE devices 
         SET user_id = ?, device_type = ?, model = COALESCE(?, model), os_version = COALESCE(?, os_version),
             is_active = TRUE, last_active_at = NOW()
         WHERE fcm_token = ?`,
        [req.user.id, device_type, model, os_version, fcm_token]
      );
      return success(res, { deviceId: existing[0].id }, 'Device token updated');
    } else {
      const id = uuidv4();
      await query(
        `INSERT INTO devices (id, user_id, fcm_token, device_type, model, os_version, is_active, last_active_at)
         VALUES (?, ?, ?, ?, ?, ?, TRUE, NOW())`,
        [id, req.user.id, fcm_token, device_type, model || null, os_version || null]
      );
      return success(res, { deviceId: id }, 'Device registered successfully', 201);
    }
  } catch (err) {
    return error(res, 'Device registration failed', 500, err.message);
  }
}

/**
 * Unregister device token (e.g. on logout)
 */
async function unregisterDevice(req, res) {
  try {
    const { fcm_token } = req.body;
    if (fcm_token) {
      await query('UPDATE devices SET is_active = FALSE WHERE fcm_token = ?', [fcm_token]);
    }
    return success(res, null, 'Device deactivated');
  } catch (err) {
    return error(res, 'Failed to unregister device', 500);
  }
}

module.exports = {
  registerDevice,
  unregisterDevice
};
