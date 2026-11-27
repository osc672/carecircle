const express = require('express');
const router = express.Router();
const medicineController = require('../controllers/medicineController');
const { authenticate } = require('../middleware/auth');

router.use(authenticate);

router.post('/', medicineController.addMedicine);
router.get('/', medicineController.getMedicines);
router.post('/confirm-taken', medicineController.handleConfirmTaken);
router.post('/snooze', medicineController.handleSnooze);
router.post('/skip', medicineController.handleSkip);
router.put('/:id/stock', medicineController.updateStock);
router.get('/reports/adherence', medicineController.getAdherenceReport);

module.exports = router;
