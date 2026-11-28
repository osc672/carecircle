const path = require('path');
require('dotenv').config({ path: path.resolve(__dirname, '../.env') });
const http = require('http');
const { app } = require('../src/server');

const testPort = 8089;
const server = app.listen(testPort, async () => {
  console.log(`Test server running on port ${testPort}`);

  function post(path, body, headers = {}) {
    return new Promise((resolve, reject) => {
      const data = JSON.stringify(body);
      const req = http.request(
        {
          hostname: '127.0.0.1',
          port: testPort,
          path,
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
            'Content-Length': Buffer.byteLength(data),
            ...headers
          }
        },
        (res) => {
          let buf = '';
          res.on('data', (c) => (buf += c));
          res.on('end', () => {
            try {
              resolve({ status: res.statusCode, data: JSON.parse(buf) });
            } catch (e) {
              resolve({ status: res.statusCode, raw: buf });
            }
          });
        }
      );
      req.on('error', reject);
      req.write(data);
      req.end();
    });
  }

  try {
    const testPhone = '99999' + Math.floor(10000 + Math.random() * 90000);
    console.log(`1. Testing Registration with phone: ${testPhone}`);
    const regRes = await post('/api/auth/register', {
      full_name: 'Test Local User',
      phone_number: testPhone,
      password: 'Password@123',
      role: 'family_member'
    });
    console.log('Register status:', regRes.status, 'Response:', JSON.stringify(regRes.data));
    if (regRes.status !== 201) throw new Error('Registration failed');

    const token = regRes.data.data.tokens.accessToken;
    console.log('senior_mode_enabled type:', typeof regRes.data.data.user.senior_mode_enabled, regRes.data.data.user.senior_mode_enabled);
    if (typeof regRes.data.data.user.senior_mode_enabled !== 'boolean') {
        throw new Error('senior_mode_enabled is not a boolean!');
    }

    console.log(`2. Testing Login with phone: ${testPhone}`);
    const loginRes = await post('/api/auth/login', {
      login_id: testPhone,
      password: 'Password@123'
    });
    console.log('Login status:', loginRes.status, 'User:', loginRes.data?.data?.user?.fullName);
    if (loginRes.status !== 200) throw new Error('Login failed');

    console.log('3. Testing Family Creation');
    const famRes = await post(
      '/api/families',
      { name: 'Test Parivar' },
      { Authorization: `Bearer ${token}` }
    );
    console.log('Family create status:', famRes.status, 'Family:', famRes.data?.data);
    if (famRes.status !== 201) throw new Error('Family creation failed');

    console.log('4. Testing Demo Senior Login (u-senior-001 by phone)');
    const seniorLogin = await post('/api/auth/login', {
      login_id: '9800000002',
      password: 'Password@123'
    });
    console.log('Senior login status:', seniorLogin.status, 'Role:', seniorLogin.data?.data?.user?.role, 'SeniorMode:', seniorLogin.data?.data?.user?.senior_mode_enabled);
    if (seniorLogin.status !== 200 || seniorLogin.data?.data?.user?.role !== 'senior') {
      throw new Error('Senior phone login failed!');
    }

    console.log('5. Testing Caregiver Login (Anitha Reddy by email)');
    const caregiverLogin = await post('/api/auth/login', {
      login_id: 'anitha.reddy@example.com',
      password: 'Password@123'
    });
    console.log('Caregiver login status:', caregiverLogin.status, 'Role:', caregiverLogin.data?.data?.user?.role);
    if (caregiverLogin.status !== 200 || caregiverLogin.data?.data?.user?.role !== 'caregiver') {
      throw new Error('Caregiver login failed!');
    }

    console.log('6. Testing Family Member Login (Rahul Sharma by phone)');
    const familyLogin = await post('/api/auth/login', {
      login_id: '9800000003',
      password: 'Password@123'
    });
    console.log('Family login status:', familyLogin.status, 'Role:', familyLogin.data?.data?.user?.role);
    if (familyLogin.status !== 200 || familyLogin.data?.data?.user?.role !== 'family_member') {
      throw new Error('Family member login failed!');
    }

    console.log('\n=========================================');
    console.log('ALL LOCAL BACKEND AUTH TESTS PASSED! 🎉');
    console.log('=========================================');
    process.exit(0);
  } catch (err) {
    console.error('TEST ERROR:', err);
    process.exit(1);
  } finally {
    server.close();
  }
});
