const { v4: uuidv4 } = require('uuid');
const { query, transaction } = require('../config/database');
const { success, error } = require('../utils/apiResponse');

// Helper to generate a 7-character invite code
function generateInviteCode() {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
  let result = 'CARE';
  for (let i = 0; i < 4; i++) {
    result += chars.charAt(Math.floor(Math.random() * chars.length));
  }
  return result;
}

/**
 * Create a new Family Circle
 */
async function createFamily(req, res) {
  try {
    const { name, description, avatar_url, role_in_family = 'admin', relationship = 'Family Creator' } = req.body;
    if (!name) return error(res, 'Family circle name is required', 400);

    const familyId = uuidv4();
    const inviteCode = generateInviteCode();

    await transaction(async (conn) => {
      // 1. Insert family circle
      await conn.execute(
        `INSERT INTO family_circles (id, name, description, avatar_url, invite_code, created_by)
         VALUES (?, ?, ?, ?, ?, ?)`,
        [familyId, name, description || null, avatar_url || null, inviteCode, req.user.id]
      );

      // 2. Add creator as primary admin member
      await conn.execute(
        `INSERT INTO family_members (id, family_id, user_id, relationship, role, status)
         VALUES (?, ?, ?, ?, ?, 'active')`,
        [uuidv4(), familyId, req.user.id, relationship, 'admin']
      );

      // 3. Grant full permissions
      await conn.execute(
        `INSERT INTO family_permissions (id, family_id, user_id, can_manage_medicines, can_view_health, can_manage_appointments, can_receive_sos, can_manage_finances)
         VALUES (?, ?, ?, TRUE, TRUE, TRUE, TRUE, TRUE)`,
        [uuidv4(), familyId, req.user.id]
      );

      // 4. Create default group conversation for the family
      await conn.execute(
        `INSERT INTO conversations (id, family_id, title, is_group)
         VALUES (?, ?, ?, TRUE)`,
        [uuidv4(), familyId, `${name} Chat`]
      );
    });

    return success(res, {
      id: familyId,
      name,
      invite_code: inviteCode
    }, 'Family Circle created successfully', 201);
  } catch (err) {
    console.error('[Create Family Error]', err);
    return error(res, 'Failed to create family circle', 500, err.message);
  }
}

/**
 * Join a Family Circle using Invite Code
 */
async function joinFamily(req, res) {
  try {
    const { invite_code, relationship = 'Family Member', role = 'member' } = req.body;
    if (!invite_code) return error(res, 'Invite code is required', 400);

    const families = await query('SELECT * FROM family_circles WHERE invite_code = ? AND is_active = TRUE', [invite_code.toUpperCase().trim()]);
    if (families.length === 0) {
      return error(res, 'Invalid or expired invite code', 404);
    }

    const family = families[0];

    // Check if already a member
    const existing = await query('SELECT id FROM family_members WHERE family_id = ? AND user_id = ?', [family.id, req.user.id]);
    if (existing.length > 0) {
      return error(res, 'You are already a member of this Family Circle', 409);
    }

    const memberRole = req.user.role === 'senior' ? 'elderly' : (req.user.role === 'caregiver' ? 'caregiver' : role);
    const isPrimaryElderly = memberRole === 'elderly';

    await transaction(async (conn) => {
      await conn.execute(
        `INSERT INTO family_members (id, family_id, user_id, relationship, role, is_primary_elderly, status)
         VALUES (?, ?, ?, ?, ?, ?, 'active')`,
        [uuidv4(), family.id, req.user.id, relationship, memberRole, isPrimaryElderly]
      );

      await conn.execute(
        `INSERT INTO family_permissions (id, family_id, user_id, can_manage_medicines, can_view_health, can_manage_appointments, can_receive_sos)
         VALUES (?, ?, ?, TRUE, TRUE, TRUE, TRUE)`,
        [uuidv4(), family.id, req.user.id]
      );
    });

    return success(res, {
      familyId: family.id,
      familyName: family.name,
      role: memberRole
    }, `Successfully joined ${family.name}!`);
  } catch (err) {
    console.error('[Join Family Error]', err);
    return error(res, 'Failed to join family circle', 500, err.message);
  }
}

/**
 * Get Family Details & Members
 */
async function getFamilyDetails(req, res) {
  try {
    const { id } = req.params;

    const [family] = await query('SELECT * FROM family_circles WHERE id = ?', [id]);
    if (!family) return error(res, 'Family circle not found', 404);

    const members = await query(
      `SELECT fm.id AS member_id, fm.relationship, fm.role AS family_role, fm.is_primary_elderly, fm.joined_at,
              u.id AS user_id, u.full_name, u.email, u.phone_number, u.role AS system_role,
              u.profile_image_url, u.senior_mode_enabled, u.blood_group,
              fp.can_manage_medicines, fp.can_view_health, fp.can_manage_appointments, fp.can_receive_sos, fp.can_manage_finances
       FROM family_members fm
       JOIN users u ON u.id = fm.user_id
       LEFT JOIN family_permissions fp ON fp.family_id = fm.family_id AND fp.user_id = fm.user_id
       WHERE fm.family_id = ? AND fm.status = 'active'`,
      [id]
    );

    const sanitizedMembers = members.map(m => ({
      ...m,
      is_primary_elderly: Boolean(m.is_primary_elderly),
      senior_mode_enabled: Boolean(m.senior_mode_enabled == 1 || m.senior_mode_enabled === true || m.system_role === 'senior'),
      can_manage_medicines: Boolean(m.can_manage_medicines),
      can_view_health: Boolean(m.can_view_health),
      can_manage_appointments: Boolean(m.can_manage_appointments),
      can_receive_sos: Boolean(m.can_receive_sos),
      can_manage_finances: Boolean(m.can_manage_finances)
    }));

    return success(res, {
      ...family,
      members: sanitizedMembers
    });
  } catch (err) {
    return error(res, 'Failed to retrieve family details', 500, err.message);
  }
}

/**
 * Get Family Dashboard Overview (High-level summary for the mobile home screen)
 */
async function getFamilyDashboard(req, res) {
  try {
    let familyId = req.params.id;
    if (!familyId || familyId.trim() === '' || familyId === 'null') {
      const fams = await query(
        `SELECT family_id FROM family_members WHERE user_id = ? AND status = 'active' LIMIT 1`,
        [req.user.id]
      );
      familyId = fams.length > 0 ? fams[0].family_id : 'fc-sharma-001';
    }
    const elderlyId = req.query.elderlyId;

    // 1. Fetch elderly members in this circle
    const elderlyMembers = await query(
      `SELECT u.id, u.full_name, u.profile_image_url, u.blood_group
       FROM family_members fm
       JOIN users u ON u.id = fm.user_id
       WHERE fm.family_id = ? AND fm.role = 'elderly' AND fm.status = 'active'`,
      [familyId]
    );

    const targetElderlyId = elderlyId || (elderlyMembers.length > 0 ? elderlyMembers[0].id : null);

    // 2. Today's Medicine Logs
    let todayMedicines = [];
    if (targetElderlyId) {
      todayMedicines = await query(
        `SELECT ml.id AS log_id, ml.scheduled_for, ml.taken_at, COALESCE(ml.status, 'pending') AS status,
                m.id AS medicine_id, m.name, m.dosage, m.before_after_food, m.color_code,
                ms.time_of_day, ms.reminder_time
         FROM medicines m
         LEFT JOIN medicine_schedules ms ON ms.medicine_id = m.id AND ms.is_active = TRUE
         LEFT JOIN medicine_logs ml ON ml.medicine_id = m.id AND ml.schedule_id = ms.id AND DATE(ml.scheduled_for) = CURDATE()
         WHERE m.family_id = ? AND m.elderly_id = ? AND m.is_active = TRUE
         ORDER BY ms.reminder_time ASC`,
        [familyId, targetElderlyId]
      );
    }

    // 3. Today's Check-in Status
    let todayCheckin = null;
    if (targetElderlyId) {
      const checkins = await query(
        `SELECT * FROM daily_checkins WHERE family_id = ? AND elderly_id = ? AND DATE(checkin_time) = CURDATE() ORDER BY checkin_time DESC LIMIT 1`,
        [familyId, targetElderlyId]
      );
      if (checkins.length > 0) todayCheckin = checkins[0];
    }

    // 4. Upcoming Doctor Appointments
    const appointments = await query(
      `SELECT * FROM appointments 
       WHERE family_id = ? AND status = 'scheduled'
       ORDER BY appointment_date ASC LIMIT 10`,
      [familyId]
    );

    // 4b. Today's Care Tasks
    const todayTasks = await query(
      `SELECT dt.*, ta.id AS assignment_id, COALESCE(ta.status, 'pending') AS completion_status, ta.completed_at
       FROM daily_tasks dt
       LEFT JOIN task_assignments ta ON ta.task_id = dt.id AND ta.target_date = CURDATE()
       WHERE dt.family_id = ?
       ORDER BY dt.scheduled_time ASC`,
      [familyId]
    );

    // 5. Active Emergency Alerts
    const activeAlerts = await query(
      `SELECT ea.*, u.full_name AS elderly_name
       FROM emergency_alerts ea
       LEFT JOIN users u ON u.id = ea.elderly_id
       WHERE (
         ea.family_id = ? 
         OR ea.family_id IN (SELECT family_id FROM family_members WHERE user_id = ?)
         OR ea.elderly_id = ?
         OR ea.elderly_id IN (SELECT user_id FROM family_members WHERE family_id = ?)
       ) AND ea.status = 'active'
       ORDER BY ea.trigger_time DESC`,
      [familyId, req.user.id, targetElderlyId || req.user.id, familyId]
    );

    // 6. Recent Vitals
    let latestVitals = {};
    if (targetElderlyId) {
      const vitals = await query(
        `SELECT metric_type, metric_value, secondary_value, unit, recorded_at
         FROM health_records
         WHERE elderly_id = ?
         ORDER BY recorded_at DESC LIMIT 6`,
        [targetElderlyId]
      );
      latestVitals = vitals;
    }

    return success(res, {
      elderlyMembers,
      selectedElderlyId: targetElderlyId,
      todayMedicines,
      todayCheckin,
      todayTasks,
      upcomingAppointments: appointments,
      activeAlerts,
      latestVitals
    });
  } catch (err) {
    console.error('[Dashboard Error]', err);
    return error(res, 'Failed to fetch dashboard data', 500, err.message);
  }
}

module.exports = {
  createFamily,
  joinFamily,
  getFamilyDetails,
  getFamilyDashboard
};
