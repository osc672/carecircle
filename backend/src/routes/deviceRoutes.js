const express = require('express');
const router = express.Router();
const deviceController = require('../controllers/deviceController');
const { authenticate } = require('../middleware/auth');

router.use(authenticate);

router.post('/register', deviceController.registerDevice);
router.post('/unregister', deviceController.unregisterDevice);

module.exports = router;
