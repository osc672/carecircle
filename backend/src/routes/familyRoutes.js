const express = require('express');
const router = express.Router();
const familyController = require('../controllers/familyController');
const { authenticate } = require('../middleware/auth');
const { requireFamilyAccess } = require('../middleware/rbac');

router.use(authenticate);

router.post('/', familyController.createFamily);
router.post('/join', familyController.joinFamily);
router.get('/:id', requireFamilyAccess('id'), familyController.getFamilyDetails);
router.get('/:id/dashboard', requireFamilyAccess('id'), familyController.getFamilyDashboard);

module.exports = router;
