const express = require('express');
const router = express.Router();
const { query } = require('../config/database');
const { runMigrations } = require('../../migrations/migrate');

const authRoutes = require('./authRoutes');
const familyRoutes = require('./familyRoutes');
const medicineRoutes = require('./medicineRoutes');
const emergencyRoutes = require('./emergencyRoutes');
const healthRoutes = require('./healthRoutes');
const appointmentRoutes = require('./appointmentRoutes');
const dailyCareRoutes = require('./dailyCareRoutes');
const marketplaceRoutes = require('./marketplaceRoutes');
const expenseRoutes = require('./expenseRoutes');
const chatRoutes = require('./chatRoutes');
const deviceRoutes = require('./deviceRoutes');
const adminRoutes = require('./adminRoutes');

// Mount Modules
router.use('/auth', authRoutes);
router.use('/families', familyRoutes);
router.use('/medicines', medicineRoutes);
router.use('/emergency', emergencyRoutes);
router.use('/health-records', healthRoutes);
router.use('/appointments', appointmentRoutes);
router.use('/daily-care', dailyCareRoutes);
router.use('/marketplace', marketplaceRoutes);
router.use('/expenses', expenseRoutes);
router.use('/chat', chatRoutes);
router.use('/devices', deviceRoutes);
router.use('/admin', adminRoutes);

// Health check endpoint for Railway & monitoring
router.get('/health', (req, res) => {
  res.status(200).json({
    status: 'healthy',
    application: 'CareCircle API',
    uptime: process.uptime(),
    timestamp: new Date().toISOString()
  });
});

// Self-healing database migration endpoint for cloud deployment
router.get('/setup-database', async (req, res) => {
  try {
    if (!process.argv.includes('--seed')) {
      process.argv.push('--seed');
    }
    await runMigrations();
    const tables = await query('SHOW TABLES');
    return res.status(200).json({
      success: true,
      message: 'Cloud Database successfully migrated and seeded with CareCircle schema and initial accounts!',
      tablesCount: tables.length,
      tables: tables.map(t => Object.values(t)[0]),
      timestamp: new Date().toISOString()
    });
  } catch (err) {
    console.error('Setup Database Endpoint Error:', err);
    return res.status(500).json({
      success: false,
      error: err.message || err.toString()
    });
  }
});

module.exports = router;
