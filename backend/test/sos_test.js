const path = require('path');
require('dotenv').config({ path: path.resolve(__dirname, '../.env') });
const http = require('http');
const { app } = require('../src/server');

const testPort = 8092;
const server = app.listen(testPort, async () => {
  console.log(`SOS test server listening on port ${testPort}`);

  function req(method, path, body = null, token = null) {
    return new Promise((resolve, reject) => {
      const data = body ? JSON.stringify(body) : null;
      const headers = { 'Content-Type': 'application/json' };
      if (data) headers['Content-Length'] = Buffer.byteLength(data);
      if (token) headers['Authorization'] = `Bearer ${token}`;

      const r = http.request(
        { hostname: '127.0.0.1', port: testPort, path, method, headers },
        (res) => {
          let b = '';
          res.on('data', (c) => (b += c));
          res.on('end', () => {
            try {
              resolve({ status: res.statusCode, data: JSON.parse(b) });
            } catch (e) {
              resolve({ status: res.statusCode, raw: b });
            }
          });
        }
      );
      r.on('error', reject);
      if (data) r.write(data);
      r.end();
    });
  }

  try {
    // 1. Senior logs in
    console.log('1. Senior login (Lakshmi Sharma)...');
    const seniorLogin = await req('POST', '/api/auth/login', {
      login_id: '9800000002',
      password: 'Password@123'
    });
    if (seniorLogin.status !== 200) throw new Error('Senior login failed');
    const seniorToken = seniorLogin.data.data.tokens.accessToken;

    // 2. Senior triggers SOS
    console.log('2. Senior triggers Emergency SOS...');
    const sosRes = await req(
      'POST',
      '/api/emergency/sos',
      {
        latitude: 17.4156,
        longitude: 78.4357,
        location_address: 'Road No 12, Banjara Hills, Hyderabad'
      },
      seniorToken
    );
    console.log('SOS response status:', sosRes.status, 'data:', sosRes.data);
    if (sosRes.status !== 201) throw new Error('SOS trigger failed');
    const alertId = sosRes.data.data.alertId;

    // 3. Grandson logs in
    console.log('3. Grandson login (Rahul Sharma)...');
    const rahulLogin = await req('POST', '/api/auth/login', {
      login_id: '9800000003',
      password: 'Password@123'
    });
    if (rahulLogin.status !== 200) throw new Error('Rahul login failed');
    const rahulToken = rahulLogin.data.data.tokens.accessToken;

    // 4. Grandson checks dashboard
    console.log('4. Grandson checks dashboard for active SOS...');
    const rahulDash = await req('GET', '/api/families/fc-sharma-001/dashboard', null, rahulToken);
    const activeAlertsGrandson = rahulDash.data?.data?.activeAlerts || [];
    console.log('Grandson activeAlerts count:', activeAlertsGrandson.length);
    if (activeAlertsGrandson.length === 0) throw new Error('Grandson did not receive active SOS alert!');
    console.log('Grandson received alert for:', activeAlertsGrandson[0].elderly_name);

    // 5. Nurse logs in
    console.log('5. Nurse login (Anitha Reddy)...');
    const nurseLogin = await req('POST', '/api/auth/login', {
      login_id: 'anitha.reddy@example.com',
      password: 'Password@123'
    });
    if (nurseLogin.status !== 200) throw new Error('Nurse login failed');
    const nurseToken = nurseLogin.data.data.tokens.accessToken;

    // 6. Nurse checks dashboard
    console.log('6. Nurse checks duty station dashboard for active SOS...');
    const nurseDash = await req('GET', '/api/families/fc-sharma-001/dashboard', null, nurseToken);
    const activeAlertsNurse = nurseDash.data?.data?.activeAlerts || [];
    console.log('Nurse activeAlerts count:', activeAlertsNurse.length);
    if (activeAlertsNurse.length === 0) throw new Error('Nurse did not receive active SOS alert!');

    // 7. Resolve the alert
    console.log('7. Resolving SOS alert...');
    const resolveRes = await req(
      'POST',
      `/api/emergency/${alertId}/resolve`,
      { resolution_notes: 'All safe now' },
      rahulToken
    );
    console.log('Resolve status:', resolveRes.status);
    if (resolveRes.status !== 200) throw new Error('Resolve failed');

    // 8. Re-check dashboard
    const dashAfter = await req('GET', '/api/families/fc-sharma-001/dashboard', null, seniorToken);
    console.log('Active alerts after resolution:', dashAfter.data?.data?.activeAlerts?.length);
    if (dashAfter.data?.data?.activeAlerts?.length !== 0) throw new Error('Alert still active after resolution!');

    console.log('\n======================================================');
    console.log('🎉 EMERGENCY SOS MULTI-ROLE TEST 100% PASSED!');
    console.log('======================================================');
    process.exit(0);
  } catch (err) {
    console.error('TEST ERROR:', err.message);
    process.exit(1);
  } finally {
    server.close();
  }
});
