const express = require('express');
const router = express.Router();
const emergencyController = require('../controllers/emergencyController');
const { authenticate } = require('../middleware/auth');

router.use(authenticate);

router.post('/sos', emergencyController.triggerSOS);
router.post('/:id/acknowledge', emergencyController.acknowledgeSOS);
router.post('/:id/resolve', emergencyController.resolveSOS);
router.get('/history', emergencyController.getEmergencyHistory);
router.get('/contacts', emergencyController.getEmergencyContacts);
router.post('/contacts', emergencyController.addEmergencyContact);

module.exports = router;
