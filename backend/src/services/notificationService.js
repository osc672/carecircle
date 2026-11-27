const { v4: uuidv4 } = require('uuid');
const { query } = require('../config/database');
const { sendPushNotification } = require('../config/firebase');

/**
 * Send notification to a specific user and all their registered devices
 */
async function notifyUser(userId, { title, body, category = 'general', payload = {}, familyId = null }) {
  try {
    const notificationId = uuidv4();

    // 1. Persist notification in database
    await query(
      `INSERT INTO notifications (id, user_id, family_id, title, body, category, payload_json, is_read)
       VALUES (?, ?, ?, ?, ?, ?, ?, FALSE)`,
      [notificationId, userId, familyId, title, body, category, JSON.stringify(payload)]
    );

    // 2. Fetch active FCM device tokens for user
    const devices = await query(
      `SELECT id, fcm_token FROM devices WHERE user_id = ? AND is_active = TRUE`,
      [userId]
    );

    if (devices.length === 0) {
      console.log(`[NotificationService] No active devices found for user ${userId}`);
      return { notificationId, sentDevices: 0 };
    }

    const tokens = devices.map(d => d.fcm_token);
    const fcmPayload = {
      title,
      body,
      data: {
        notificationId,
        category,
        familyId: familyId || '',
        ...payload
      },
      priority: category === 'sos' ? 'high' : 'normal'
    };

    // 3. Deliver via FCM
    const fcmResult = await sendPushNotification(tokens, fcmPayload);

    // 4. Log delivery status per device
    for (const dev of devices) {
      await query(
        `INSERT INTO notification_delivery_logs (id, notification_id, device_id, channel, status)
         VALUES (?, ?, ?, 'fcm', 'sent')`,
        [uuidv4(), notificationId, dev.id]
      );
    }

    return { notificationId, sentDevices: tokens.length, fcmResult };
  } catch (err) {
    console.error('[NotificationService notifyUser Error]', err);
    throw err;
  }
}

/**
 * Send notification to all authorized members of a family circle
 * (e.g. For SOS emergency or medicine taken/delayed)
 */
async function notifyFamilyMembers(familyId, { title, body, category = 'general', payload = {}, excludeUserId = null, requiredPermission = null }) {
  try {
    let sql = `
      SELECT fm.user_id 
      FROM family_members fm
      LEFT JOIN family_permissions fp ON fp.family_id = fm.family_id AND fp.user_id = fm.user_id
      WHERE fm.family_id = ? AND fm.status = 'active'
    `;
    const params = [familyId];

    if (excludeUserId) {
      sql += ` AND fm.user_id != ?`;
      params.push(excludeUserId);
    }

    if (requiredPermission) {
      sql += ` AND (fp.${requiredPermission} = TRUE OR fm.role = 'admin')`;
    }

    const members = await query(sql, params);
    const results = [];

    for (const member of members) {
      const res = await notifyUser(member.user_id, {
        title,
        body,
        category,
        payload,
        familyId
      });
      results.push(res);
    }

    return results;
  } catch (err) {
    console.error('[NotificationService notifyFamilyMembers Error]', err);
    throw err;
  }
}

module.exports = {
  notifyUser,
  notifyFamilyMembers
};
