const express = require('express');
const router = express.Router();
const appointmentController = require('../controllers/appointmentController');
const { authenticate } = require('../middleware/auth');

router.use(authenticate);

router.get('/doctors', appointmentController.getDoctors);
router.post('/doctors', appointmentController.addDoctor);
router.get('/', appointmentController.getAppointments);
router.post('/', appointmentController.createAppointment);
router.put('/:id/status', appointmentController.updateAppointmentStatus);

module.exports = router;
