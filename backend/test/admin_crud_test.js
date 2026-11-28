const path = require('path');
require('dotenv').config({ path: path.resolve(__dirname, '../.env') });
const http = require('http');
const { app } = require('../src/server');

const testPort = 8092;
const server = app.listen(testPort, async () => {
  console.log(`Test server running on port ${testPort}`);

  function request(method, path, body = null, headers = {}) {
    return new Promise((resolve, reject) => {
      const data = body ? JSON.stringify(body) : null;
      const reqHeaders = {
        'Content-Type': 'application/json',
        ...headers
      };
      if (data) {
        reqHeaders['Content-Length'] = Buffer.byteLength(data);
      }

      const req = http.request(
        {
          hostname: '127.0.0.1',
          port: testPort,
          path,
          method,
          headers: reqHeaders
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
      if (data) req.write(data);
      req.end();
    });
  }

  try {
    console.log('--- STARTING ADMIN USER CRUD VERIFICATION ---');

    // 1. Login as Admin
    console.log('1. Logging in as Administrator (admin@carecircle.app)...');
    const loginRes = await request('POST', '/api/auth/login', {
      login_id: 'admin@carecircle.app',
      password: 'Password@123'
    });
    if (loginRes.status !== 200) {
      throw new Error(`Admin login failed: ${JSON.stringify(loginRes.data)}`);
    }
    const token = loginRes.data?.data?.tokens?.accessToken;
    console.log('   Admin logged in successfully!');

    const authHeaders = { Authorization: `Bearer ${token}` };

    // 2. Fetch Users
    console.log('2. Fetching user list via GET /api/admin/users...');
    const usersRes = await request('GET', '/api/admin/users', null, authHeaders);
    if (usersRes.status !== 200) {
      throw new Error(`Get users failed: ${JSON.stringify(usersRes.data)}`);
    }
    const initialUsers = usersRes.data?.data || [];
    console.log(`   Found ${initialUsers.length} total users in directory.`);

    // 3. Create a New User
    const testPhone = `+9199999${Math.floor(10000 + Math.random() * 90000)}`;
    const testEmail = `testuser_${Date.now()}@example.com`;
    console.log(`3. Creating a new test member (${testEmail}, ${testPhone})...`);
    const createRes = await request('POST', '/api/admin/users', {
      full_name: 'Test Family Member',
      email: testEmail,
      phone_number: testPhone,
      password: 'Password@123',
      role: 'family_member',
      blood_group: 'A+',
      preferred_language: 'te'
    }, authHeaders);

    if (createRes.status !== 201) {
      throw new Error(`Create user failed: ${JSON.stringify(createRes.data)}`);
    }
    const createdUser = createRes.data?.data;
    console.log(`   User created successfully with ID: ${createdUser.id}, Name: ${createdUser.full_name}`);

    // 4. Update the User
    console.log('4. Updating user full name to "Updated Member Name"...');
    const updateRes = await request('PUT', `/api/admin/users/${createdUser.id}`, {
      full_name: 'Updated Member Name',
      blood_group: 'AB+'
    }, authHeaders);
    if (updateRes.status !== 200) {
      throw new Error(`Update user failed: ${JSON.stringify(updateRes.data)}`);
    }
    console.log(`   User updated. New name: ${updateRes.data?.data?.full_name}, Blood: ${updateRes.data?.data?.blood_group}`);

    // 5. Toggle Status
    console.log('5. Toggling user active status to false (suspending)...');
    const statusRes = await request('PUT', `/api/admin/users/${createdUser.id}/status`, {
      is_active: false
    }, authHeaders);
    if (statusRes.status !== 200) {
      throw new Error(`Status toggle failed: ${JSON.stringify(statusRes.data)}`);
    }
    console.log(`   User status toggled. is_active: ${statusRes.data?.data?.is_active}`);

    // 6. Test Safety Lock: Trying to delete root admin
    console.log('6. Verifying safety lock: Attempting to delete root admin (u-admin-001)...');
    const deleteAdminRes = await request('DELETE', '/api/admin/users/u-admin-001', null, authHeaders);
    if (deleteAdminRes.status === 403) {
      console.log('   PASSED: Server correctly rejected deletion of u-admin-001 with 403 Forbidden!');
    } else {
      throw new Error(`SAFETY VIOLATION: u-admin-001 deletion gave status ${deleteAdminRes.status}`);
    }

    // 7. Delete the Created Test User
    console.log(`7. Deleting test user ${createdUser.id}...`);
    const deleteRes = await request('DELETE', `/api/admin/users/${createdUser.id}`, null, authHeaders);
    if (deleteRes.status !== 200) {
      throw new Error(`Delete test user failed: ${JSON.stringify(deleteRes.data)}`);
    }
    console.log(`   Deleted test user successfully: ${deleteRes.data?.message}`);

    console.log('--- ALL ADMIN CRUD TESTS PASSED SUCCESSFULLY! ---');
    server.close(() => process.exit(0));
  } catch (err) {
    console.error('TEST FAILED:', err.message);
    server.close(() => process.exit(1));
  }
});
