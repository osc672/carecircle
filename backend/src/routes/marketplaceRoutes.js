const express = require('express');
const router = express.Router();
const marketplaceController = require('../controllers/marketplaceController');
const { authenticate } = require('../middleware/auth');

router.use(authenticate);

router.get('/categories', marketplaceController.getCategories);
router.get('/caregivers', marketplaceController.getCaregivers);
router.post('/bookings', marketplaceController.createBooking);
router.get('/bookings', marketplaceController.getBookings);
router.put('/bookings/:id/status', marketplaceController.updateBookingStatus);

module.exports = router;
