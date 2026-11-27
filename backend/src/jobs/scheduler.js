const cron = require('node-cron');
const { v4: uuidv4 } = require('uuid');
const { query } = require('../config/database');
const { notifyUser, notifyFamilyMembers } = require('../services/notificationService');

/**
 * Initialize background cron scheduler
 */
function initScheduler() {
  console.log('[Scheduler] Initializing CareCircle background tasks...');

  // --------------------------------------------------------------------------
  // 1. Due Medicine Reminders (Every 1 Minute)
  // --------------------------------------------------------------------------
  cron.schedule('* * * * *', async () => {
    try {
      const now = new Date();
      // Format current HH:MM:00 in Asia/Kolkata (or user timezone)
      const currentTimeStr = now.toTimeString().slice(0, 5) + ':00';
      const todayDateStr = now.toISOString().slice(0, 10);
      const scheduledForStr = `${todayDateStr} ${currentTimeStr}`;

      // Query active schedules matching current minute
      const dueSchedules = await query(
        `SELECT ms.id AS schedule_id, ms.reminder_time, ms.dose_quantity, ms.time_of_day,
                m.id AS medicine_id, m.name AS medicine_name, m.dosage, m.before_after_food,
                m.family_id, m.elderly_id, u.full_name AS elderly_name
         FROM medicine_schedules ms
         JOIN medicines m ON m.id = ms.medicine_id
         JOIN users u ON u.id = m.elderly_id
         WHERE ms.is_active = TRUE 
           AND m.is_active = TRUE
           AND TIME_FORMAT(ms.reminder_time, '%H:%i:00') = ?
           AND m.start_date <= CURDATE()
           AND (m.end_date IS NULL OR m.end_date >= CURDATE())`,
        [currentTimeStr]
      );

      for (const item of dueSchedules) {
        // Idempotency check: see if log already exists for this schedule & date
        const existingLogs = await query(
          `SELECT id FROM medicine_logs 
           WHERE medicine_id = ? AND schedule_id = ? AND DATE(scheduled_for) = CURDATE()`,
          [item.medicine_id, item.schedule_id]
        );

        let logId;
        if (existingLogs.length === 0) {
          logId = uuidv4();
          await query(
            `INSERT INTO medicine_logs (id, medicine_id, schedule_id, elderly_id, scheduled_for, status)
             VALUES (?, ?, ?, ?, ?, 'pending')`,
            [logId, item.medicine_id, item.schedule_id, item.elderly_id, scheduledForStr]
          );
        } else {
          logId = existingLogs[0].id;
        }

        // 1. Notify Elderly Member directly
        await notifyUser(item.elderly_id, {
          title: `💊 Time for your Medicine: ${item.medicine_name}`,
          body: `Please take ${item.dosage} (${item.before_after_food.replace('_', ' ')}). Tap to confirm.`,
          category: 'medicine',
          payload: {
            medicineId: item.medicine_id,
            logId,
            scheduleId: item.schedule_id,
            medicineName: item.medicine_name,
            dosage: item.dosage,
            type: 'reminder_due'
          },
          familyId: item.family_id
        });

        // 2. Notify Authorized Family Members
        await notifyFamilyMembers(item.family_id, {
          title: `🔔 Scheduled Medicine: ${item.elderly_name}`,
          body: `${item.medicine_name} (${item.dosage}) is due now for ${item.elderly_name}.`,
          category: 'medicine',
          payload: {
            medicineId: item.medicine_id,
            logId,
            scheduleId: item.schedule_id,
            elderlyId: item.elderly_id,
            medicineName: item.medicine_name
          },
          excludeUserId: item.elderly_id,
          requiredPermission: 'can_manage_medicines'
        });
      }
    } catch (err) {
      console.error('[Scheduler Medicine Check Error]', err.message);
    }
  });

  // --------------------------------------------------------------------------
  // 2. Overdue Medicine Escalation (Every 15 Minutes)
  // --------------------------------------------------------------------------
  cron.schedule('*/15 * * * *', async () => {
    try {
      // Find pending logs scheduled between 30 and 120 minutes ago
      const overdueLogs = await query(
        `SELECT ml.id AS log_id, ml.scheduled_for, m.name AS medicine_name, m.dosage,
                m.family_id, m.elderly_id, u.full_name AS elderly_name
         FROM medicine_logs ml
         JOIN medicines m ON m.id = ml.medicine_id
         JOIN users u ON u.id = ml.elderly_id
         WHERE ml.status = 'pending'
           AND ml.scheduled_for <= DATE_SUB(NOW(), INTERVAL 30 MINUTE)
           AND ml.scheduled_for >= DATE_SUB(NOW(), INTERVAL 120 MINUTE)`
      );

      for (const log of overdueLogs) {
        // Send urgent reminder to family
        await notifyFamilyMembers(log.family_id, {
          title: `⚠️ Overdue Medicine Alert: ${log.elderly_name}`,
          body: `${log.elderly_name} has not confirmed taking ${log.medicine_name} (${log.dosage}) scheduled at ${log.scheduled_for}. Please check in.`,
          category: 'medicine',
          payload: {
            logId: log.log_id,
            type: 'overdue_escalation'
          },
          requiredPermission: 'can_manage_medicines'
        });
      }
    } catch (err) {
      console.error('[Scheduler Overdue Check Error]', err.message);
    }
  });

  // --------------------------------------------------------------------------
  // 3. Daily Safety Check-In Deadline (Daily at 11:30 AM)
  // --------------------------------------------------------------------------
  cron.schedule('30 11 * * *', async () => {
    try {
      // Find elderly members who have not checked in today
      const missedCheckins = await query(
        `SELECT fm.family_id, fm.user_id AS elderly_id, u.full_name AS elderly_name
         FROM family_members fm
         JOIN users u ON u.id = fm.user_id
         WHERE fm.role = 'elderly' AND fm.status = 'active'
           AND fm.user_id NOT IN (
             SELECT elderly_id FROM daily_checkins WHERE DATE(checkin_time) = CURDATE()
           )`
      );

      for (const item of missedCheckins) {
        await notifyFamilyMembers(item.family_id, {
          title: `ℹ️ Daily Check-In Pending: ${item.elderly_name}`,
          body: `${item.elderly_name} has not completed their morning check-in today. A quick call or message is recommended.`,
          category: 'checkin',
          payload: {
            elderlyId: item.elderly_id,
            type: 'missed_checkin'
          }
        });
      }
    } catch (err) {
      console.error('[Scheduler Check-in Error]', err.message);
    }
  });

  console.log('[Scheduler] Cron jobs running smoothly.');
}

module.exports = {
  initScheduler
};
