const { v4: uuidv4 } = require('uuid');
const { query } = require('../config/database');
const { success, error } = require('../utils/apiResponse');
const { notifyFamilyMembers } = require('../services/notificationService');

/**
 * Submit Daily Safety Check-In
 */
async function submitCheckin(req, res) {
  try {
    const { family_id, elderly_id, status, notes } = req.body;
    const targetElderlyId = elderly_id || req.user.id;

    if (!family_id || !status) {
      return error(res, 'family_id and status (good/unwell/need_help) are required', 400);
    }

    const id = uuidv4();
    await query(
      `INSERT INTO daily_checkins (id, family_id, elderly_id, status, notes, checkin_time)
       VALUES (?, ?, ?, ?, ?, NOW())`,
      [id, family_id, targetElderlyId, status, notes || null]
    );

    // If status is unwell or need_help, alert family immediately
    if (status === 'unwell' || status === 'need_help') {
      const [elderly] = await query('SELECT full_name FROM users WHERE id = ?', [targetElderlyId]);
      const elderlyName = elderly ? elderly.full_name : 'Elderly Member';

      notifyFamilyMembers(family_id, {
        title: status === 'need_help' ? `🚨 Need Help: ${elderlyName}` : `⚠️ Feeling Unwell: ${elderlyName}`,
        body: `${elderlyName} reported: "${notes || (status === 'need_help' ? 'Needs immediate help' : 'Feeling unwell')}". Please reach out.`,
        category: 'checkin',
        payload: {
          elderlyId: targetElderlyId,
          checkinStatus: status
        }
      }).catch(err => console.error('[Checkin Notification Error]', err.message));
    }

    return success(res, { id, status, checkin_time: new Date().toISOString() }, 'Check-in recorded', 201);
  } catch (err) {
    return error(res, 'Failed to record check-in', 500, err.message);
  }
}

/**
 * Get Daily Tasks with Today's Completion Status
 */
async function getDailyTasks(req, res) {
  try {
    let { family_id, elderly_id } = req.query;
    if (!family_id) {
      const fams = await query(
        `SELECT family_id FROM family_members WHERE user_id = ? AND status = 'active' LIMIT 1`,
        [req.user.id]
      );
      family_id = fams.length > 0 ? fams[0].family_id : 'fc-sharma-001';
    }

    const tasks = await query(
      `SELECT dt.*, ta.id AS assignment_id, COALESCE(ta.status, 'pending') AS completion_status, ta.completed_at
       FROM daily_tasks dt
       LEFT JOIN task_assignments ta ON ta.task_id = dt.id AND ta.target_date = CURDATE()
       WHERE dt.family_id = ?
       ORDER BY dt.scheduled_time ASC`,
      [family_id]
    );

    return success(res, tasks);
  } catch (err) {
    return error(res, 'Failed to fetch daily tasks', 500, err.message);
  }
}

/**
 * Create a new care task
 */
async function createTask(req, res) {
  try {
    let { family_id, elderly_id, title, description, category = 'other', scheduled_time, is_critical = false, is_recurring = false } = req.body;
    if (!title) return error(res, 'Task title is required', 400);

    const validCategories = ['breakfast', 'lunch', 'dinner', 'water', 'walking', 'exercise', 'bathing', 'medicine', 'other'];
    const sanitizedCategory = validCategories.includes(String(category).toLowerCase()) ? String(category).toLowerCase() : 'other';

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

    const taskId = uuidv4();
    await query(
      `INSERT INTO daily_tasks (id, family_id, elderly_id, title, description, category, scheduled_time, is_recurring, created_by)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      [taskId, family_id, elderly_id, title, description || null, sanitizedCategory, scheduled_time || '09:00:00', Boolean(is_recurring ?? is_critical), req.user.id]
    );

    notifyFamilyMembers(family_id, {
      title: `📋 New Task: ${title}`,
      body: `A new care routine "${title}" was added for ${scheduled_time || 'today'}.`,
      category: 'task',
      payload: { taskId, title }
    }).catch(err => console.error('[Task Notify Error]', err.message));

    return success(res, {
      id: taskId,
      family_id,
      elderly_id,
      title,
      description,
      scheduled_time: scheduled_time || '09:00:00',
      category,
      completion_status: 'pending'
    }, 'Care task created successfully', 201);
  } catch (err) {
    return error(res, 'Failed to create task', 500, err.message);
  }
}

/**
 * Toggle Task Completion
 */
async function toggleTaskStatus(req, res) {
  try {
    const { task_id } = req.params;
    const { status = 'completed', notes } = req.body;

    const existing = await query(
      `SELECT id FROM task_assignments WHERE task_id = ? AND target_date = CURDATE()`,
      [task_id]
    );

    if (existing.length === 0) {
      await query(
        `INSERT INTO task_assignments (id, task_id, assigned_to, target_date, status, completed_at, completed_by, notes)
         VALUES (?, ?, ?, CURDATE(), ?, NOW(), ?, ?)`,
        [uuidv4(), task_id, req.user.id, status, req.user.id, notes || null]
      );
    } else {
      await query(
        `UPDATE task_assignments 
         SET status = ?, completed_at = NOW(), completed_by = ?, notes = ?
         WHERE id = ?`,
        [status, req.user.id, notes || null, existing[0].id]
      );
    }

    return success(res, { status }, 'Task status updated');
  } catch (err) {
    return error(res, 'Failed to update task status', 500, err.message);
  }
}

/**
 * Water & Hydration Tracker
 */
async function recordWaterIntake(req, res) {
  try {
    const { family_id, elderly_id, amount_ml = 250 } = req.body;
    await query(
      `UPDATE water_schedules 
       SET current_intake_ml = current_intake_ml + ?
       WHERE family_id = ? AND elderly_id = ?`,
      [amount_ml, family_id, elderly_id]
    );

    const [water] = await query('SELECT * FROM water_schedules WHERE family_id = ? AND elderly_id = ?', [family_id, elderly_id]);
    return success(res, water || { current_intake_ml: amount_ml }, 'Water intake recorded');
  } catch (err) {
    return error(res, 'Failed to log water', 500, err.message);
  }
}

module.exports = {
  submitCheckin,
  getDailyTasks,
  createTask,
  toggleTaskStatus,
  recordWaterIntake
};
