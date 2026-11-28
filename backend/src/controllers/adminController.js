const { v4: uuidv4 } = require('uuid');
const bcrypt = require('bcryptjs');
const { query } = require('../config/database');
const { success, error } = require('../utils/apiResponse');

/**
 * Get Admin Platform Analytics Overview
 */
async function getDashboardOverview(req, res) {
  try {
    const [userStats] = await query(`
      SELECT 
        COUNT(*) as total_users,
        SUM(CASE WHEN role = 'senior' THEN 1 ELSE 0 END) as total_seniors,
        SUM(CASE WHEN role = 'family_member' THEN 1 ELSE 0 END) as total_family_members,
        SUM(CASE WHEN role = 'caregiver' THEN 1 ELSE 0 END) as total_caregivers,
        SUM(CASE WHEN is_active = TRUE THEN 1 ELSE 0 END) as active_users
      FROM users
    `);

    const [familyStats] = await query(`SELECT COUNT(*) as total_families FROM family_circles WHERE is_active = TRUE`);
    
    const [bookingStats] = await query(`
      SELECT 
        COUNT(*) as total_bookings,
        SUM(CASE WHEN status = 'completed' THEN 1 ELSE 0 END) as completed_bookings,
        SUM(CASE WHEN status = 'pending' THEN 1 ELSE 0 END) as pending_bookings,
        COALESCE(SUM(total_price), 0) as gross_booking_value
      FROM bookings
    `);

    const [caregiverStats] = await query(`
      SELECT 
        SUM(CASE WHEN verification_status = 'pending' THEN 1 ELSE 0 END) as pending_approvals,
        SUM(CASE WHEN verification_status = 'approved' THEN 1 ELSE 0 END) as approved_caregivers
      FROM caregivers
    `);

    const [alertStats] = await query(`
      SELECT 
        COUNT(*) as total_alerts,
        SUM(CASE WHEN status = 'active' THEN 1 ELSE 0 END) as active_emergencies
      FROM emergency_alerts
    `);

    return success(res, {
      users: userStats,
      families: familyStats.total_families,
      bookings: bookingStats,
      caregivers: caregiverStats,
      emergencies: alertStats
    });
  } catch (err) {
    console.error('[Admin Dashboard Error]', err);
    return error(res, 'Failed to fetch admin overview', 500, err.message);
  }
}

/**
 * List & Search Users
 */
async function getUsers(req, res) {
  try {
    const { search, role, page = 1, limit = 20 } = req.query;
    let sql = `SELECT id, full_name, email, phone_number, role, is_active, preferred_language, created_at FROM users WHERE 1=1`;
    const params = [];

    if (search) {
      sql += ` AND (full_name LIKE ? OR email LIKE ? OR phone_number LIKE ?)`;
      params.push(`%${search}%`, `%${search}%`, `%${search}%`);
    }
    if (role) {
      sql += ` AND role = ?`;
      params.push(role);
    }

    sql += ` ORDER BY created_at DESC LIMIT ? OFFSET ?`;
    params.push(parseInt(limit, 10), (parseInt(page, 10) - 1) * parseInt(limit, 10));

    const users = await query(sql, params);
    return success(res, users);
  } catch (err) {
    return error(res, 'Failed to list users', 500, err.message);
  }
}

/**
 * Toggle User Activation Status
 */
async function toggleUserStatus(req, res) {
  try {
    const { id } = req.params;
    const { is_active } = req.body;
    await query('UPDATE users SET is_active = ? WHERE id = ?', [is_active, id]);
    return success(res, null, `User status updated to ${is_active ? 'Active' : 'Deactivated'}`);
  } catch (err) {
    return error(res, 'Failed to update user status', 500);
  }
}

/**
 * Review Caregivers (Approve or Reject)
 */
async function getPendingCaregivers(req, res) {
  try {
    const list = await query(
      `SELECT cg.*, u.full_name, u.email, u.phone_number, u.profile_image_url, sc.name AS category_name
       FROM caregivers cg
       JOIN users u ON u.id = cg.user_id
       JOIN service_categories sc ON sc.id = cg.service_category_id
       ORDER BY cg.created_at ASC`
    );
    return success(res, list);
  } catch (err) {
    return error(res, 'Failed to fetch caregiver applications', 500, err.message);
  }
}

async function reviewCaregiver(req, res) {
  try {
    const { id } = req.params;
    const { status } = req.body; // 'approved' or 'rejected' or 'suspended'
    if (!['approved', 'rejected', 'suspended'].includes(status)) {
      return error(res, 'Invalid status', 400);
    }

    await query(
      `UPDATE caregivers 
       SET verification_status = ?, verified_by = ?, verified_at = NOW()
       WHERE id = ?`,
      [status, req.user.id, id]
    );

    return success(res, null, `Caregiver application marked as ${status}`);
  } catch (err) {
    return error(res, 'Failed to update caregiver review', 500);
  }
}

/**
 * Notification delivery logs
 */
async function getNotificationLogs(req, res) {
  try {
    const logs = await query(
      `SELECT ndl.*, n.title, n.category, u.full_name as recipient_name
       FROM notification_delivery_logs ndl
       JOIN notifications n ON n.id = ndl.notification_id
       JOIN users u ON u.id = n.user_id
       ORDER BY ndl.sent_at DESC LIMIT 100`
    );
    return success(res, logs);
  } catch (err) {
    return error(res, 'Failed to fetch notification logs', 500, err.message);
  }
}

/**
 * Create a new user from Admin panel
 */
async function createUser(req, res) {
  try {
    const {
      full_name,
      email,
      phone_number,
      password = 'Password@123',
      role = 'family_member',
      blood_group,
      preferred_language = 'en',
      family_id = 'fc-sharma-001'
    } = req.body;

    if (!full_name || (!email && !phone_number)) {
      return error(res, 'Full name and email or phone are required', 400);
    }

    const trimmedPhone = phone_number ? String(phone_number).trim() : null;
    const userEmail = email ? String(email).trim().toLowerCase() : `user_${Date.now()}@carecircle.app`;

    // Check duplicate
    const existing = await query('SELECT id FROM users WHERE email = ? OR (phone_number IS NOT NULL AND phone_number = ?)', [userEmail, trimmedPhone]);
    if (existing.length > 0) {
      return error(res, 'An account with this email or phone number already exists', 409);
    }

    const salt = await bcrypt.genSalt(10);
    const password_hash = await bcrypt.hash(password, salt);
    const userId = uuidv4();
    const isSenior = Boolean(role === 'senior');

    await query(
      `INSERT INTO users (
        id, full_name, email, phone_number, password_hash, role,
        blood_group, preferred_language, senior_mode_enabled, is_active, is_verified
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE, TRUE)`,
      [userId, full_name, userEmail, trimmedPhone, password_hash, role, blood_group || null, preferred_language, isSenior]
    );

    // If family_id provided, add to family_members
    if (family_id) {
      const famRole = isSenior ? 'elderly' : (role === 'caregiver' ? 'caregiver' : 'member');
      await query(
        `INSERT INTO family_members (id, family_id, user_id, relationship, role, is_primary_elderly, status)
         VALUES (?, ?, ?, ?, ?, ?, 'active')`,
        [uuidv4(), family_id, userId, role === 'senior' ? 'Grandmother' : (role === 'caregiver' ? 'Caregiver' : 'Family Member'), famRole, isSenior]
      ).catch(() => {});
      
      await query(
        `INSERT INTO family_permissions (id, family_id, user_id, can_manage_medicines, can_view_health, can_manage_appointments, can_receive_sos)
         VALUES (?, ?, ?, TRUE, TRUE, TRUE, TRUE)`,
        [uuidv4(), family_id, userId]
      ).catch(() => {});
    }

    return success(res, {
      id: userId,
      full_name,
      email: userEmail,
      phone_number: trimmedPhone,
      role,
      is_active: true
    }, 'User created successfully', 201);
  } catch (err) {
    console.error('[Admin Create User Error]', err);
    return error(res, 'Failed to create user', 500, err.message);
  }
}

/**
 * Update an existing user from Admin panel
 */
async function updateUser(req, res) {
  try {
    const { id } = req.params;
    const { full_name, email, phone_number, role, blood_group, is_active, preferred_language } = req.body;

    const [user] = await query('SELECT * FROM users WHERE id = ?', [id]);
    if (!user) return error(res, 'User not found', 404);

    const isSenior = role ? (role === 'senior') : user.senior_mode_enabled;

    await query(
      `UPDATE users SET
        full_name = COALESCE(?, full_name),
        email = COALESCE(?, email),
        phone_number = COALESCE(?, phone_number),
        role = COALESCE(?, role),
        blood_group = COALESCE(?, blood_group),
        is_active = COALESCE(?, is_active),
        preferred_language = COALESCE(?, preferred_language),
        senior_mode_enabled = ?
       WHERE id = ?`,
      [
        full_name || null,
        email || null,
        phone_number || null,
        role || null,
        blood_group || null,
        typeof is_active === 'boolean' ? is_active : null,
        preferred_language || null,
        isSenior,
        id
      ]
    );

    return success(res, { id, full_name, email, role }, 'User updated successfully');
  } catch (err) {
    return error(res, 'Failed to update user', 500, err.message);
  }
}

/**
 * Delete a user from Admin panel
 */
async function deleteUser(req, res) {
  try {
    const { id } = req.params;
    
    // Prevent deleting the main system admin
    if (id === 'u-admin-001') {
      return error(res, 'Cannot delete the primary System Administrator account', 403);
    }

    // Clean up relations
    await query('DELETE FROM user_sessions WHERE user_id = ?', [id]).catch(() => {});
    await query('DELETE FROM devices WHERE user_id = ?', [id]).catch(() => {});
    await query('DELETE FROM family_permissions WHERE user_id = ?', [id]).catch(() => {});
    await query('DELETE FROM family_members WHERE user_id = ?', [id]).catch(() => {});
    await query('DELETE FROM health_records WHERE elderly_id = ?', [id]).catch(() => {});
    await query('DELETE FROM notifications WHERE user_id = ?', [id]).catch(() => {});
    await query('DELETE FROM caregivers WHERE user_id = ?', [id]).catch(() => {});
    
    await query('DELETE FROM users WHERE id = ?', [id]);

    return success(res, null, 'User and associated data permanently deleted');
  } catch (err) {
    return error(res, 'Failed to delete user', 500, err.message);
  }
}

module.exports = {
  getDashboardOverview,
  getUsers,
  createUser,
  updateUser,
  deleteUser,
  toggleUserStatus,
  getPendingCaregivers,
  reviewCaregiver,
  getNotificationLogs
};
