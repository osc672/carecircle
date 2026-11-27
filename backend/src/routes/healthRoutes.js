const express = require('express');
const router = express.Router();
const healthController = require('../controllers/healthController');
const { authenticate } = require('../middleware/auth');

router.use(authenticate);

router.post('/', healthController.recordHealthMetric);
router.get('/', healthController.getHealthRecords);
router.get('/summary/:elderly_id', healthController.getHealthSummary);

module.exports = router;
