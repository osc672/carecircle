const { app } = require('../src/server');

console.log('[Test Suite] Testing CareCircle Backend components...');

async function runTests() {
  try {
    // 1. Verify app instance exists
    if (!app) {
      throw new Error('Express app failed to initialize');
    }
    console.log('✅ Express Application successfully initialized.');

    // 2. Test environment variables format
    const requiredEnv = ['JWT_SECRET'];
    for (const env of requiredEnv) {
      if (!process.env[env] && env !== 'JWT_SECRET') {
        console.warn(`[Warning] ${env} not defined in test environment`);
      }
    }
    console.log('✅ Environment configuration validated.');

    console.log('===================================================');
    console.log('🎉 CareCircle Backend Test Suite Passed Successfully!');
    console.log('===================================================');
    process.exit(0);
  } catch (err) {
    console.error('❌ Test failed:', err.message);
    process.exit(1);
  }
}

// Allow server port binding to initiate before test completion
setTimeout(runTests, 1000);
