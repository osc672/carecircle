const admin = require('firebase-admin');

let firebaseInitialized = false;

// Initialize Firebase Cloud Messaging if credentials are provided
function initFirebase() {
  if (firebaseInitialized) return;

  try {
    if (process.env.FIREBASE_SERVICE_ACCOUNT_JSON) {
      const serviceAccount = JSON.parse(process.env.FIREBASE_SERVICE_ACCOUNT_JSON);
      admin.initializeApp({
        credential: admin.credential.cert(serviceAccount)
      });
      firebaseInitialized = true;
      console.log('[Firebase Admin] Initialized with Service Account JSON');
    } else if (process.env.FIREBASE_PROJECT_ID && process.env.FIREBASE_CLIENT_EMAIL && process.env.FIREBASE_PRIVATE_KEY) {
      admin.initializeApp({
        credential: admin.credential.cert({
          projectId: process.env.FIREBASE_PROJECT_ID,
          clientEmail: process.env.FIREBASE_CLIENT_EMAIL,
          privateKey: process.env.FIREBASE_PRIVATE_KEY.replace(/\\n/g, '\n')
        })
      });
      firebaseInitialized = true;
      console.log('[Firebase Admin] Initialized with Environment Credentials');
    } else {
      console.log('[Firebase Admin] Running in Development/Mock notification mode (no FCM credentials supplied). Delivery will be logged locally.');
    }
  } catch (error) {
    console.error('[Firebase Admin Init Error]', error.message);
  }
}

initFirebase();

/**
 * Send Multicast Push Notification
 * @param {Array<string>} tokens Device FCM tokens
 * @param {Object} payload { title, body, data, priority }
 */
async function sendPushNotification(tokens, { title, body, data = {}, priority = 'high' }) {
  if (!tokens || tokens.length === 0) {
    return { successCount: 0, failureCount: 0, responses: [] };
  }

  // Filter out invalid/empty tokens
  const validTokens = tokens.filter(t => typeof t === 'string' && t.trim().length > 10);
  if (validTokens.length === 0) {
    return { successCount: 0, failureCount: 0, responses: [] };
  }

  if (!firebaseInitialized) {
    console.log(`[FCM Mock Push Notification] To ${validTokens.length} devices:`);
    console.log(` -> Title: ${title}`);
    console.log(` -> Body: ${body}`);
    console.log(` -> Data:`, JSON.stringify(data));
    return {
      successCount: validTokens.length,
      failureCount: 0,
      responses: validTokens.map(t => ({ token: t, success: true, messageId: `mock-msg-${Date.now()}` }))
    };
  }

  try {
    const stringifiedData = {};
    for (const [key, val] of Object.entries(data)) {
      stringifiedData[key] = typeof val === 'string' ? val : JSON.stringify(val);
    }

    const message = {
      notification: {
        title,
        body
      },
      data: stringifiedData,
      android: {
        priority: priority === 'high' ? 'high' : 'normal',
        notification: {
          channelId: data.category === 'sos' ? 'carecircle_emergency' : 'carecircle_medicines',
          sound: 'default',
          color: '#7134B5',
          clickAction: 'FLUTTER_NOTIFICATION_CLICK'
        }
      },
      tokens: validTokens
    };

    const response = await admin.messaging().sendEachForMulticast(message);
    console.log(`[FCM Push] Sent to ${validTokens.length} devices. Success: ${response.successCount}, Failures: ${response.failureCount}`);
    return response;
  } catch (error) {
    console.error('[FCM Send Error]', error.message);
    return {
      successCount: 0,
      failureCount: validTokens.length,
      error: error.message
    };
  }
}

module.exports = {
  admin,
  sendPushNotification,
  isInitialized: () => firebaseInitialized
};
