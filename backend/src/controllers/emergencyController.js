const { v4: uuidv4 } = require('uuid');
const { query, transaction } = require('../config/database');
const { success, error } = require('../utils/apiResponse');
const { notifyFamilyMembers } = require('../services/notificationService');

/**
 * Trigger Emergency SOS
 * Creates high-priority emergency alert and blasts FCM notification to family
 */
async function triggerSOS(req, res) {
  try {
    let {
      family_id,
      elderly_id,
      latitude,
      longitude,
      location_address,
      trigger_type = 'sos_button'
    } = req.body || {};

    let targetElderlyId = (elderly_id && String(elderly_id).trim() !== '') ? elderly_id : req.user.id;

    let targetFamilyId = (family_id && String(family_id).trim() !== '') ? family_id : null;
    if (!targetFamilyId) {
      // Auto-lookup active family circle for the current user
      const userFams = await query(
        `SELECT family_id FROM family_members WHERE user_id = ? AND status = 'active' LIMIT 1`,
        [req.user.id]
      );
      if (userFams.length > 0) {
        targetFamilyId = userFams[0].family_id;
      } else {
        const [defaultFam] = await query(`SELECT id FROM family_circles WHERE is_active = TRUE LIMIT 1`);
        targetFamilyId = defaultFam ? defaultFam.id : 'fc-sharma-001';
      }
    }

    const alertId = uuidv4();

    // 1. Fetch elderly name
    const [elderly] = await query('SELECT full_name, phone_number FROM users WHERE id = ?', [targetElderlyId]);
    const elderlyName = elderly ? elderly.full_name : (req.user.full_name || 'Senior Member');

    // 2. Insert emergency alert
    await query(
      `INSERT INTO emergency_alerts (
        id, family_id, elderly_id, latitude, longitude, location_address, trigger_type, status
      ) VALUES (?, ?, ?, ?, ?, ?, ?, 'active')`,
      [alertId, targetFamilyId, targetElderlyId, latitude || null, longitude || null, location_address || 'Banjara Hills, Hyderabad', trigger_type]
    );

    // 3. Immediately dispatch high-priority notifications to family members
    const mapsLink = (latitude && longitude) ? `https://maps.google.com/?q=${latitude},${longitude}` : null;
    
    notifyFamilyMembers(targetFamilyId, {
      title: `🚨 EMERGENCY SOS: ${elderlyName} Needs Help!`,
      body: `${elderlyName} pressed the Emergency SOS button.${location_address ? ` Location: ${location_address}` : ''} Tap immediately to respond.`,
      category: 'sos',
      payload: {
        alertId,
        elderlyId: targetElderlyId,
        elderlyName,
        elderlyPhone: elderly ? elderly.phone_number : '',
        latitude: latitude ? String(latitude) : '',
        longitude: longitude ? String(longitude) : '',
        locationAddress: location_address || '',
        mapsLink: mapsLink || ''
      },
      excludeUserId: targetElderlyId,
      requiredPermission: 'can_receive_sos'
    }).catch(err => console.error('[SOS Blast Error]', err.message));

    return success(res, {
      alertId,
      status: 'active',
      familyId: targetFamilyId,
      elderlyId: targetElderlyId,
      elderlyName,
      triggerTime: new Date().toISOString()
    }, 'Emergency SOS alert activated! Family members have been notified.', 201);
  } catch (err) {
    console.error('[Trigger SOS Error]', err);
    return error(res, 'Failed to trigger emergency SOS', 500, err.message);
  }
}

/**
 * Acknowledge an active SOS alert
 */
async function acknowledgeSOS(req, res) {
  try {
    const { id: alertId } = req.params;
    const { response_message } = req.body || {};

    await query(
      `INSERT INTO emergency_acknowledgements (id, alert_id, user_id, response_message)
       VALUES (?, ?, ?, ?)`,
      [uuidv4(), alertId, req.user.id, response_message || 'Acknowledged - responding now!']
    );

    await query(`UPDATE emergency_alerts SET status = 'acknowledged' WHERE id = ? AND status = 'active'`, [alertId]);

    return success(res, null, 'SOS acknowledged');
  } catch (err) {
    return error(res, 'Failed to acknowledge alert', 500, err.message);
  }
}

/**
 * Resolve an emergency alert
 */
async function resolveSOS(req, res) {
  try {
    const { id: alertId } = req.params;
    const { resolution_notes } = req.body || {};

    await query(
      `UPDATE emergency_alerts 
       SET status = 'resolved', resolved_at = NOW(), resolved_by = ?, resolution_notes = ?
       WHERE id = ? OR (status = 'active' AND family_id IN (SELECT family_id FROM family_members WHERE user_id = ?))`,
      [req.user.id, resolution_notes || 'Resolved safely', alertId, req.user.id]
    );

    return success(res, null, 'Emergency alert marked as resolved');
  } catch (err) {
    return error(res, 'Failed to resolve alert', 500, err.message);
  }
}

/**
 * Get active alerts and history
 */
async function getEmergencyHistory(req, res) {
  try {
    const { family_id } = req.query;
    if (!family_id) return error(res, 'family_id is required', 400);

    const alerts = await query(
      `SELECT ea.*, u.full_name AS elderly_name, u.phone_number AS elderly_phone,
              res.full_name AS resolved_by_name
       FROM emergency_alerts ea
       JOIN users u ON u.id = ea.elderly_id
       LEFT JOIN users res ON res.id = ea.resolved_by
       WHERE ea.family_id = ?
       ORDER BY ea.trigger_time DESC LIMIT 50`,
      [family_id]
    );

    return success(res, alerts);
  } catch (err) {
    return error(res, 'Failed to fetch emergency history', 500, err.message);
  }
}

/**
 * Emergency Contacts CRUD
 */
async function getEmergencyContacts(req, res) {
  try {
    const { family_id, elderly_id } = req.query;
    const contacts = await query(
      `SELECT * FROM emergency_contacts WHERE family_id = ? AND elderly_id = ? ORDER BY priority_order ASC`,
      [family_id, elderly_id]
    );
    return success(res, contacts);
  } catch (err) {
    return error(res, 'Failed to fetch emergency contacts', 500, err.message);
  }
}

async function addEmergencyContact(req, res) {
  try {
    const { family_id, elderly_id, name, relationship, phone_number, is_primary = false, priority_order = 1 } = req.body;
    const id = uuidv4();
    await query(
      `INSERT INTO emergency_contacts (id, family_id, elderly_id, name, relationship, phone_number, is_primary, priority_order)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?)`,
      [id, family_id, elderly_id, name, relationship, phone_number, is_primary, priority_order]
    );
    return success(res, { id, name, phone_number }, 'Emergency contact added', 201);
  } catch (err) {
    return error(res, 'Failed to add emergency contact', 500, err.message);
  }
}

module.exports = {
  triggerSOS,
  acknowledgeSOS,
  resolveSOS,
  getEmergencyHistory,
  getEmergencyContacts,
  addEmergencyContact
};
