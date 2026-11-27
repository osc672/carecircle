const { v4: uuidv4 } = require('uuid');
const { query } = require('../config/database');
const { success, error } = require('../utils/apiResponse');

/**
 * Get Service Categories & Services
 */
async function getCategories(req, res) {
  try {
    const categories = await query('SELECT * FROM service_categories WHERE is_active = TRUE ORDER BY name ASC');
    for (const cat of categories) {
      cat.services = await query('SELECT * FROM services WHERE category_id = ? AND is_active = TRUE', [cat.id]);
    }
    return success(res, categories);
  } catch (err) {
    return error(res, 'Failed to fetch categories', 500, err.message);
  }
}

/**
 * Search Verified Caregivers
 */
async function getCaregivers(req, res) {
  try {
    const { category_id, service_area } = req.query;
    let sql = `
      SELECT cg.*, u.full_name, u.profile_image_url, u.preferred_language, sc.name AS category_name
      FROM caregivers cg
      JOIN users u ON u.id = cg.user_id
      JOIN service_categories sc ON sc.id = cg.service_category_id
      WHERE cg.verification_status = 'approved' AND cg.is_available = TRUE
    `;
    const params = [];

    if (category_id) {
      sql += ` AND cg.service_category_id = ?`;
      params.push(category_id);
    }
    if (service_area) {
      sql += ` AND cg.service_area LIKE ?`;
      params.push(`%${service_area}%`);
    }

    sql += ` ORDER BY cg.rating_average DESC`;
    const caregivers = await query(sql, params);
    return success(res, caregivers);
  } catch (err) {
    return error(res, 'Failed to fetch caregivers', 500, err.message);
  }
}

/**
 * Create Caregiver Booking
 */
async function createBooking(req, res) {
  try {
    const { family_id, elderly_id, caregiver_id, service_id, booking_start, booking_end, total_price, family_notes } = req.body;
    if (!family_id || !caregiver_id || !service_id || !booking_start || !booking_end) {
      return error(res, 'Family, caregiver, service, and dates are required', 400);
    }

    const id = uuidv4();
    await query(
      `INSERT INTO bookings (
        id, family_id, elderly_id, caregiver_id, service_id, booking_start, booking_end,
        total_price, status, family_notes
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'pending', ?)`,
      [id, family_id, elderly_id, caregiver_id, service_id, booking_start, booking_end, total_price, family_notes || null]
    );

    return success(res, { id, status: 'pending' }, 'Booking request placed successfully', 201);
  } catch (err) {
    return error(res, 'Booking creation failed', 500, err.message);
  }
}

/**
 * Get Bookings for a Family or Caregiver
 */
async function getBookings(req, res) {
  try {
    const { family_id, caregiver_id, status } = req.query;
    let sql = `
      SELECT b.*, s.name AS service_name, u.full_name AS elderly_name, cu.full_name AS caregiver_name, cg.title AS caregiver_title
      FROM bookings b
      JOIN services s ON s.id = b.service_id
      JOIN users u ON u.id = b.elderly_id
      JOIN caregivers cg ON cg.id = b.caregiver_id
      JOIN users cu ON cu.id = cg.user_id
      WHERE 1=1
    `;
    const params = [];

    if (family_id) {
      sql += ` AND b.family_id = ?`;
      params.push(family_id);
    }
    if (caregiver_id) {
      sql += ` AND b.caregiver_id = ?`;
      params.push(caregiver_id);
    }
    if (status) {
      sql += ` AND b.status = ?`;
      params.push(status);
    }

    sql += ` ORDER BY b.booking_start DESC`;
    const bookings = await query(sql, params);
    return success(res, bookings);
  } catch (err) {
    return error(res, 'Failed to fetch bookings', 500, err.message);
  }
}

/**
 * Update Booking Status (Accept / Reject / Complete)
 */
async function updateBookingStatus(req, res) {
  try {
    const { id } = req.params;
    const { status, caregiver_notes } = req.body;
    await query('UPDATE bookings SET status = ?, caregiver_notes = COALESCE(?, caregiver_notes) WHERE id = ?', [status, caregiver_notes, id]);
    return success(res, null, 'Booking status updated');
  } catch (err) {
    return error(res, 'Failed to update booking status', 500, err.message);
  }
}

module.exports = {
  getCategories,
  getCaregivers,
  createBooking,
  getBookings,
  updateBookingStatus
};
