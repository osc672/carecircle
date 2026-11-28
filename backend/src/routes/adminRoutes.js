const express = require('express');
const router = express.Router();
const adminController = require('../controllers/adminController');
const { authenticate } = require('../middleware/auth');
const { requireRole } = require('../middleware/rbac');

router.use(authenticate);
router.use(requireRole('admin'));

router.get('/overview', adminController.getDashboardOverview);
router.get('/users', adminController.getUsers);
router.post('/users', adminController.createUser);
router.put('/users/:id', adminController.updateUser);
router.delete('/users/:id', adminController.deleteUser);
router.put('/users/:id/status', adminController.toggleUserStatus);
router.get('/caregivers', adminController.getPendingCaregivers);
router.put('/caregivers/:id/review', adminController.reviewCaregiver);
router.get('/notifications/logs', adminController.getNotificationLogs);

module.exports = router;
