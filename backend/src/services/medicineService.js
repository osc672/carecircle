const { v4: uuidv4 } = require('uuid');
const { query, transaction } = require('../config/database');
const { notifyUser, notifyFamilyMembers } = require('./notificationService');

/**
 * Confirm a medicine as Taken (by elderly person or assisting family member)
 * Deducts stock from inventory and notifies all authorized family members in real-time
 */
async function confirmMedicineTaken({ logId, confirmedByUserId, notes = null }) {
  return await transaction(async (conn) => {
    // 1. Fetch medicine log and medicine details
    const [logs] = await conn.execute(
      `SELECT ml.*, m.name AS medicine_name, m.dosage, m.family_id, u.full_name AS elderly_name
       FROM medicine_logs ml
       JOIN medicines m ON m.id = ml.medicine_id
       JOIN users u ON u.id = ml.elderly_id
       WHERE ml.id = ?`,
      [logId]
    );

    if (logs.length === 0) {
      throw new Error('Medicine log record not found');
    }

    const log = logs[0];
    if (log.status === 'taken') {
      return { log, alreadyTaken: true };
    }

    const now = new Date().toISOString().slice(0, 19).replace('T', ' ');

    // 2. Update log status to taken
    await conn.execute(
      `UPDATE medicine_logs 
       SET status = 'taken', taken_at = ?, confirmed_by = ?, notes = ?
       WHERE id = ?`,
      [now, confirmedByUserId, notes, logId]
    );

    // 3. Deduct stock inventory
    await conn.execute(
      `UPDATE medicine_stock 
       SET current_stock = GREATEST(0, current_stock - 1)
       WHERE medicine_id = ?`,
      [log.medicine_id]
    );

    // 4. Check remaining stock
    const [stocks] = await conn.execute(
      `SELECT current_stock, low_stock_threshold, unit FROM medicine_stock WHERE medicine_id = ?`,
      [log.medicine_id]
    );

    let lowStockAlert = false;
    if (stocks.length > 0 && stocks[0].current_stock <= stocks[0].low_stock_threshold) {
      lowStockAlert = true;
    }

    // 5. Notify family circle members of confirmation
    const [confirmer] = await conn.execute(`SELECT full_name FROM users WHERE id = ?`, [confirmedByUserId]);
    const confirmerName = confirmer.length > 0 ? confirmer[0].full_name : 'Family';

    notifyFamilyMembers(log.family_id, {
      title: `✅ Medicine Taken: ${log.medicine_name}`,
      body: `${log.elderly_name} took ${log.medicine_name} (${log.dosage}) confirmed by ${confirmerName}.`,
      category: 'medicine',
      payload: {
        medicineId: log.medicine_id,
        logId: log.id,
        status: 'taken',
        elderlyId: log.elderly_id
      },
      excludeUserId: confirmedByUserId,
      requiredPermission: 'can_manage_medicines'
    }).catch(err => console.error('[Family Notification Error]', err.message));

    // Send low stock warning if triggered
    if (lowStockAlert) {
      notifyFamilyMembers(log.family_id, {
        title: `⚠️ Low Stock Alert: ${log.medicine_name}`,
        body: `Only ${stocks[0].current_stock} ${stocks[0].unit} remaining for ${log.medicine_name}. Please reorder soon.`,
        category: 'medicine',
        payload: {
          medicineId: log.medicine_id,
          currentStock: stocks[0].current_stock
        },
        requiredPermission: 'can_manage_medicines'
      }).catch(err => console.error('[Low Stock Alert Error]', err.message));
    }

    return {
      logId,
      status: 'taken',
      takenAt: now,
      medicineName: log.medicine_name,
      remainingStock: stocks.length > 0 ? stocks[0].current_stock : null
    };
  });
}

/**
 * Snooze medicine reminder by N minutes
 */
async function snoozeMedicine({ logId, snoozeMinutes = 15, userId }) {
  const [logs] = await query(
    `SELECT ml.*, m.name AS medicine_name, m.family_id, u.full_name AS elderly_name
     FROM medicine_logs ml
     JOIN medicines m ON m.id = ml.medicine_id
     JOIN users u ON u.id = ml.elderly_id
     WHERE ml.id = ?`,
    [logId]
  );

  if (logs.length === 0) throw new Error('Medicine log not found');
  const log = logs[0];

  await query(
    `UPDATE medicine_logs SET status = 'snoozed', notes = ? WHERE id = ?`,
    [`Snoozed for ${snoozeMinutes} mins by user`, logId]
  );

  return { logId, status: 'snoozed', snoozeMinutes };
}

/**
 * Skip medicine with mandatory or optional reason
 */
async function skipMedicine({ logId, reason, userId }) {
  const [logs] = await query(
    `SELECT ml.*, m.name AS medicine_name, m.family_id, u.full_name AS elderly_name
     FROM medicine_logs ml
     JOIN medicines m ON m.id = ml.medicine_id
     JOIN users u ON u.id = ml.elderly_id
     WHERE ml.id = ?`,
    [logId]
  );

  if (logs.length === 0) throw new Error('Medicine log not found');
  const log = logs[0];

  await query(
    `UPDATE medicine_logs SET status = 'skipped', notes = ? WHERE id = ?`,
    [reason || 'Skipped by user', logId]
  );

  // Notify family members
  notifyFamilyMembers(log.family_id, {
    title: `⚠️ Medicine Skipped: ${log.medicine_name}`,
    body: `${log.elderly_name} skipped ${log.medicine_name}. Reason: ${reason || 'Not specified'}.`,
    category: 'medicine',
    payload: {
      medicineId: log.medicine_id,
      logId: log.id,
      status: 'skipped'
    },
    requiredPermission: 'can_manage_medicines'
  }).catch(err => console.error('[Skip Notification Error]', err.message));

  return { logId, status: 'skipped', reason };
}

module.exports = {
  confirmMedicineTaken,
  snoozeMedicine,
  skipMedicine
};
