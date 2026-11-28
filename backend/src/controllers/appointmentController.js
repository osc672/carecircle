const { v4: uuidv4 } = require('uuid');
const { query } = require('../config/database');
const { success, error } = require('../utils/apiResponse');
const { notifyFamilyMembers } = require('../services/notificationService');

/**
 * Add or fetch Doctors
 */
async function getDoctors(req, res) {
  try {
    const { family_id } = req.query;
    const doctors = await query('SELECT * FROM doctors WHERE family_id = ? ORDER BY name ASC', [family_id]);
    return success(res, doctors);
  } catch (err) {
    return error(res, 'Failed to fetch doctors', 500, err.message);
  }
}

async function addDoctor(req, res) {
  try {
    const { family_id, name, specialization, clinic_hospital, phone, email, address, notes } = req.body;
    if (!family_id || !name || !specialization || !clinic_hospital) {
      return error(res, 'Family, doctor name, specialization, and hospital are required', 400);
    }
    const id = uuidv4();
    await query(
      `INSERT INTO doctors (id, family_id, name, specialization, clinic_hospital, phone, email, address, notes)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      [id, family_id, name, specialization, clinic_hospital, phone || null, email || null, address || null, notes || null]
    );
    return success(res, { id, name, specialization }, 'Doctor added successfully', 201);
  } catch (err) {
    return error(res, 'Failed to add doctor', 500, err.message);
  }
}

/**
 * Appointments CRUD
 */
async function getAppointments(req, res) {
  try {
    let { family_id, elderly_id, status } = req.query;
    if (!family_id) {
      const fams = await query(
        `SELECT family_id FROM family_members WHERE user_id = ? AND status = 'active' LIMIT 1`,
        [req.user.id]
      );
      family_id = fams.length > 0 ? fams[0].family_id : 'fc-sharma-001';
    }

    let sql = `
      SELECT a.*, u.full_name AS elderly_name
      FROM appointments a
      LEFT JOIN users u ON u.id = a.elderly_id
      WHERE a.family_id = ?
    `;
    const params = [family_id];

    if (elderly_id) {
      sql += ` AND a.elderly_id = ?`;
      params.push(elderly_id);
    }
    if (status) {
      sql += ` AND a.status = ?`;
      params.push(status);
    }

    sql += ` ORDER BY a.appointment_date ASC`;
    const appointments = await query(sql, params);
    return success(res, appointments);
  } catch (err) {
    return error(res, 'Failed to fetch appointments', 500, err.message);
  }
}

async function createAppointment(req, res) {
  try {
    let {
      family_id,
      elderly_id,
      doctor_id,
      doctor_name,
      specialization,
      clinic_hospital,
      appointment_date,
      reason,
      notes
    } = req.body;

    if (!doctor_name || !appointment_date || !reason) {
      return error(res, 'Doctor name, date, and reason are required', 400);
    }

    if (!family_id) {
      const fams = await query(
        `SELECT family_id FROM family_members WHERE user_id = ? AND status = 'active' LIMIT 1`,
        [req.user.id]
      );
      family_id = fams.length > 0 ? fams[0].family_id : 'fc-sharma-001';
    }

    if (!elderly_id) {
      const [elderly] = await query(
        `SELECT user_id FROM family_members WHERE family_id = ? AND role = 'elderly' LIMIT 1`,
        [family_id]
      );
      elderly_id = elderly ? elderly.user_id : req.user.id;
    }

    const id = uuidv4();
    await query(
      `INSERT INTO appointments (
        id, family_id, elderly_id, doctor_id, doctor_name, specialization,
        clinic_hospital, appointment_date, reason, status, notes
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, 'scheduled', ?)`,
      [id, family_id, elderly_id, doctor_id || null, doctor_name, specialization || null, clinic_hospital || null, appointment_date, reason, notes || null]
    );

    // Notify family members
    const [elderly] = await query('SELECT full_name FROM users WHERE id = ?', [elderly_id]);
    const elderlyName = elderly ? elderly.full_name : 'Family member';

    notifyFamilyMembers(family_id, {
      title: `📅 New Doctor Appointment: ${doctor_name}`,
      body: `Appointment scheduled for ${elderlyName} on ${new Date(appointment_date).toLocaleString()}. Reason: ${reason}`,
      category: 'appointment',
      payload: { appointmentId: id, elderlyId: elderly_id },
      requiredPermission: 'can_manage_appointments'
    }).catch(err => console.error('[Appointment Notification Error]', err.message));

    return success(res, { id, doctor_name, appointment_date, status: 'scheduled' }, 'Appointment scheduled', 201);
  } catch (err) {
    return error(res, 'Failed to create appointment', 500, err.message);
  }
}

async function updateAppointmentStatus(req, res) {
  try {
    const { id } = req.params;
    const { status, notes } = req.body;
    await query('UPDATE appointments SET status = ?, notes = COALESCE(?, notes) WHERE id = ?', [status, notes || null, id]);
    return success(res, null, 'Appointment status updated');
  } catch (err) {
    return error(res, 'Failed to update appointment', 500, err.message);
  }
}

module.exports = {
  getDoctors,
  addDoctor,
  getAppointments,
  createAppointment,
  updateAppointmentStatus
};
