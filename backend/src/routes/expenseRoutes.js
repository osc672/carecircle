const express = require('express');
const router = express.Router();
const expenseController = require('../controllers/expenseController');
const { authenticate } = require('../middleware/auth');

router.use(authenticate);

router.get('/categories', expenseController.getCategories);
router.get('/', expenseController.getExpenses);
router.post('/', expenseController.addExpense);
router.get('/summary/monthly', expenseController.getMonthlySummary);

module.exports = router;
