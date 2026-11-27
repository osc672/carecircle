const { v4: uuidv4 } = require('uuid');
const { query } = require('../config/database');
const { success, error } = require('../utils/apiResponse');

const MEDICAL_DISCLAIMER = 'Informational only. Not intended to diagnose, treat, cure or replace professional medical advice.';

/**
 * Record a new Health Metric
 */
async function recordHealthMetric(req, res) {
  try {
    const {
      family_id,
      elderly_id,
      metric_type,
      metric_value,
      secondary_value,
      unit,
      meal_context,
      notes,
      source = 'manual',
      recorded_at
    } = req.body;

    if (!family_id || !elderly_id || !metric_type || metric_value === undefined || !unit) {
      return error(res, 'Family, elderly ID, metric type, value, and unit are required', 400);
    }

    const id = uuidv4();
    const recordedTimestamp = recorded_at || new Date().toISOString().slice(0, 19).replace('T', ' ');

    await query(
      `INSERT INTO health_records (
        id, family_id, elderly_id, metric_type, metric_value, secondary_value,
        unit, meal_context, notes, source, recorded_at
      ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      [
        id, family_id, elderly_id, metric_type, metric_value, secondary_value || null,
        unit, meal_context || null, notes || null, source, recordedTimestamp
      ]
    );

    return success(res, {
      id,
      metric_type,
      metric_value,
      secondary_value,
      unit,
      disclaimer: MEDICAL_DISCLAIMER
    }, 'Health measurement recorded successfully', 201);
  } catch (err) {
    console.error('[Record Health Error]', err);
    return error(res, 'Failed to record health metric', 500, err.message);
  }
}

/**
 * Get Health Records with Filtering
 */
async function getHealthRecords(req, res) {
  try {
    const { elderly_id, metric_type, days = 30 } = req.query;
    if (!elderly_id) return error(res, 'elderly_id is required', 400);

    let sql = `
      SELECT id, metric_type, metric_value, secondary_value, unit, meal_context, notes, source, recorded_at
      FROM health_records
      WHERE elderly_id = ?
    `;
    const params = [elderly_id];

    if (metric_type) {
      sql += ` AND metric_type = ?`;
      params.push(metric_type);
    }

    sql += ` AND recorded_at >= DATE_SUB(NOW(), INTERVAL ? DAY) ORDER BY recorded_at DESC LIMIT 100`;
    params.push(parseInt(days, 10));

    const records = await query(sql, params);

    return success(res, {
      records,
      disclaimer: MEDICAL_DISCLAIMER
    });
  } catch (err) {
    return error(res, 'Failed to fetch health records', 500, err.message);
  }
}

/**
 * Get Health Summary & Trends for Charts
 */
async function getHealthSummary(req, res) {
  try {
    const { elderly_id } = req.params;

    // Fetch latest value for key metrics
    const latestMetrics = await query(
      `SELECT hr.* 
       FROM health_records hr
       INNER JOIN (
         SELECT metric_type, MAX(recorded_at) as max_date
         FROM health_records
         WHERE elderly_id = ?
         GROUP BY metric_type
       ) latest ON hr.metric_type = latest.metric_type AND hr.recorded_at = latest.max_date
       WHERE hr.elderly_id = ?`,
      [elderly_id, elderly_id]
    );

    return success(res, {
      summary: latestMetrics,
      disclaimer: MEDICAL_DISCLAIMER
    });
  } catch (err) {
    return error(res, 'Failed to compute health summary', 500, err.message);
  }
}

module.exports = {
  recordHealthMetric,
  getHealthRecords,
  getHealthSummary,
  MEDICAL_DISCLAIMER
};
