const { v4: uuidv4 } = require('uuid');
const { query, transaction } = require('../config/database');
const { success, error } = require('../utils/apiResponse');
const { confirmMedicineTaken, snoozeMedicine, skipMedicine } = require('../services/medicineService');

/**
 * Add a new medicine along with schedules and initial stock
 */
async function addMedicine(req, res) {
  try {
    const {
      family_id,
      elderly_id,
      name,
      dosage,
      medicine_type = 'tablet',
      instructions,
      prescribing_doctor,
      image_url,
      start_date,
      end_date,
      frequency = 'daily',
      days_of_week,
      before_after_food = 'after_food',
      color_code = '#7134B5',
      schedules = [], // e.g. [{ reminder_time: '08:00:00', dose_quantity: '1', time_of_day: 'morning' }]
      initial_stock = 30,
      low_stock_threshold = 5,
      unit = 'tablets'
    } = req.body;

    if (!family_id || !elderly_id || !name || !dosage || !start_date) {
      return error(res, 'Family, elderly ID, name, dosage, and start date are required', 400);
    }

    const medicineId = uuidv4();

    await transaction(async (conn) => {
      // 1. Insert medicine
      await conn.execute(
        `INSERT INTO medicines (
          id, family_id, elderly_id, name, dosage, medicine_type, instructions,
          prescribing_doctor, image_url, start_date, end_date, frequency,
          days_of_week, before_after_food, color_code, is_active
        ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, TRUE)`,
        [
          medicineId, family_id, elderly_id, name, dosage, medicine_type, instructions || null,
          prescribing_doctor || null, image_url || null, start_date, end_date || null, frequency,
          days_of_week || null, before_after_food, color_code
        ]
      );

      // 2. Insert schedules
      if (Array.isArray(schedules) && schedules.length > 0) {
        for (const s of schedules) {
          await conn.execute(
            `INSERT INTO medicine_schedules (id, medicine_id, reminder_time, dose_quantity, time_of_day, is_active)
             VALUES (?, ?, ?, ?, ?, TRUE)`,
            [uuidv4(), medicineId, s.reminder_time, s.dose_quantity || '1', s.time_of_day || 'morning']
          );
        }
      }

      // 3. Insert initial stock
      await conn.execute(
        `INSERT INTO medicine_stock (id, medicine_id, current_stock, low_stock_threshold, unit, daily_consumption, last_refill_date)
         VALUES (?, ?, ?, ?, ?, ?, CURDATE())`,
        [uuidv4(), medicineId, initial_stock, low_stock_threshold, unit, schedules.length || 1]
      );
    });

    return success(res, { id: medicineId, name, dosage }, 'Medicine added successfully', 201);
  } catch (err) {
    console.error('[Add Medicine Error]', err);
    return error(res, 'Failed to add medicine', 500, err.message);
  }
}

/**
 * List all medicines for an elderly member
 */
async function getMedicines(req, res) {
  try {
    const { family_id, elderly_id } = req.query;
    if (!family_id) return error(res, 'family_id is required', 400);

    let sql = `
      SELECT m.*, 
             ms.current_stock, ms.low_stock_threshold, ms.unit,
             (SELECT COUNT(*) FROM medicine_schedules WHERE medicine_id = m.id AND is_active = TRUE) AS active_schedules_count
      FROM medicines m
      LEFT JOIN medicine_stock ms ON ms.medicine_id = m.id
      WHERE m.family_id = ? AND m.is_active = TRUE
    `;
    const params = [family_id];

    if (elderly_id) {
      sql += ` AND m.elderly_id = ?`;
      params.push(elderly_id);
    }

    sql += ` ORDER BY m.created_at DESC`;

    const medicines = await query(sql, params);

    // Attach schedules for each medicine
    for (const med of medicines) {
      med.schedules = await query(
        `SELECT id, reminder_time, dose_quantity, time_of_day, is_active 
         FROM medicine_schedules 
         WHERE medicine_id = ? AND is_active = TRUE`,
        [med.id]
      );
    }

    return success(res, medicines);
  } catch (err) {
    return error(res, 'Failed to fetch medicines', 500, err.message);
  }
}

/**
 * Confirm Medicine Taken (Elderly or Grandson)
 */
async function handleConfirmTaken(req, res) {
  try {
    const { log_id, notes } = req.body;
    if (!log_id) return error(res, 'log_id is required', 400);

    const result = await confirmMedicineTaken({
      logId: log_id,
      confirmedByUserId: req.user.id,
      notes
    });

    return success(res, result, 'Medicine confirmed as taken');
  } catch (err) {
    console.error('[Confirm Taken Error]', err);
    return error(res, err.message || 'Failed to confirm medicine', 500);
  }
}

/**
 * Snooze Medicine Reminder
 */
async function handleSnooze(req, res) {
  try {
    const { log_id, snooze_minutes = 15 } = req.body;
    if (!log_id) return error(res, 'log_id is required', 400);

    const result = await snoozeMedicine({
      logId: log_id,
      snoozeMinutes: snooze_minutes,
      userId: req.user.id
    });

    return success(res, result, `Reminder snoozed for ${snooze_minutes} minutes`);
  } catch (err) {
    return error(res, 'Failed to snooze reminder', 500, err.message);
  }
}

/**
 * Skip Medicine
 */
async function handleSkip(req, res) {
  try {
    const { log_id, reason } = req.body;
    if (!log_id) return error(res, 'log_id is required', 400);

    const result = await skipMedicine({
      logId: log_id,
      reason,
      userId: req.user.id
    });

    return success(res, result, 'Medicine marked as skipped');
  } catch (err) {
    return error(res, 'Failed to skip medicine', 500, err.message);
  }
}

/**
 * Refill / Update Medicine Stock
 */
async function updateStock(req, res) {
  try {
    const { id: medicineId } = req.params;
    const { added_stock, current_stock, low_stock_threshold } = req.body;

    if (added_stock !== undefined) {
      await query(
        `UPDATE medicine_stock 
         SET current_stock = current_stock + ?, last_refill_date = CURDATE()
         WHERE medicine_id = ?`,
        [added_stock, medicineId]
      );
    } else if (current_stock !== undefined) {
      await query(
        `UPDATE medicine_stock 
         SET current_stock = ?, low_stock_threshold = COALESCE(?, low_stock_threshold)
         WHERE medicine_id = ?`,
        [current_stock, low_stock_threshold, medicineId]
      );
    }

    const [stock] = await query('SELECT * FROM medicine_stock WHERE medicine_id = ?', [medicineId]);
    return success(res, stock, 'Stock updated successfully');
  } catch (err) {
    return error(res, 'Failed to update stock', 500, err.message);
  }
}

/**
 * Get Medicine Adherence History and Report
 */
async function getAdherenceReport(req, res) {
  try {
    const { elderly_id, days = 30 } = req.query;
    if (!elderly_id) return error(res, 'elderly_id is required', 400);

    const summary = await query(
      `SELECT 
         COUNT(*) AS total_scheduled,
         SUM(CASE WHEN status = 'taken' THEN 1 ELSE 0 END) AS taken_count,
         SUM(CASE WHEN status = 'missed' THEN 1 ELSE 0 END) AS missed_count,
         SUM(CASE WHEN status = 'skipped' THEN 1 ELSE 0 END) AS skipped_count
       FROM medicine_logs
       WHERE elderly_id = ? AND scheduled_for >= DATE_SUB(NOW(), INTERVAL ? DAY)`,
      [elderly_id, parseInt(days, 10)]
    );

    const stats = summary[0] || { total_scheduled: 0, taken_count: 0, missed_count: 0, skipped_count: 0 };
    const adherencePercentage = stats.total_scheduled > 0 
      ? Math.round((stats.taken_count / stats.total_scheduled) * 100)
      : 100;

    return success(res, {
      ...stats,
      adherencePercentage,
      periodDays: days
    });
  } catch (err) {
    return error(res, 'Failed to calculate adherence', 500, err.message);
  }
}

module.exports = {
  addMedicine,
  getMedicines,
  handleConfirmTaken,
  handleSnooze,
  handleSkip,
  updateStock,
  getAdherenceReport
};
