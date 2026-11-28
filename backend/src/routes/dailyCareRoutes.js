const express = require('express');
const router = express.Router();
const dailyCareController = require('../controllers/dailyCareController');
const { authenticate } = require('../middleware/auth');

router.use(authenticate);

router.post('/checkin', dailyCareController.submitCheckin);
router.get('/tasks', dailyCareController.getDailyTasks);
router.post('/tasks', dailyCareController.createTask);
router.put('/tasks/:task_id/status', dailyCareController.toggleTaskStatus);
router.post('/water', dailyCareController.recordWaterIntake);

module.exports = router;
