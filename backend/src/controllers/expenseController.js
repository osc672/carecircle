const { v4: uuidv4 } = require('uuid');
const { query } = require('../config/database');
const { success, error } = require('../utils/apiResponse');

/**
 * Get Expense Categories
 */
async function getCategories(req, res) {
  try {
    const categories = await query('SELECT * FROM expense_categories ORDER BY name ASC');
    return success(res, categories);
  } catch (err) {
    return error(res, 'Failed to fetch categories', 500, err.message);
  }
}

/**
 * Get Family Expenses
 */
async function getExpenses(req, res) {
  try {
    const { family_id, elderly_id, month, year } = req.query;
    if (!family_id) return error(res, 'family_id is required', 400);

    let sql = `
      SELECT e.*, ec.name AS category_name, ec.icon AS category_icon, u.full_name AS logged_by_name
      FROM expenses e
      JOIN expense_categories ec ON ec.id = e.category_id
      JOIN users u ON u.id = e.logged_by
      WHERE e.family_id = ?
    `;
    const params = [family_id];

    if (elderly_id) {
      sql += ` AND e.elderly_id = ?`;
      params.push(elderly_id);
    }
    if (month && year) {
      sql += ` AND MONTH(e.expense_date) = ? AND YEAR(e.expense_date) = ?`;
      params.push(month, year);
    }

    sql += ` ORDER BY e.expense_date DESC LIMIT 100`;
    const expenses = await query(sql, params);
    return success(res, expenses);
  } catch (err) {
    return error(res, 'Failed to fetch expenses', 500, err.message);
  }
}

/**
 * Add Expense
 */
async function addExpense(req, res) {
  try {
    const { family_id, elderly_id, category_id, amount, currency = 'INR', expense_date, description, receipt_url } = req.body;
    if (!family_id || !category_id || !amount || !expense_date || !description) {
      return error(res, 'Family, category, amount, date, and description are required', 400);
    }

    const id = uuidv4();
    await query(
      `INSERT INTO expenses (id, family_id, elderly_id, category_id, amount, currency, expense_date, description, receipt_url, logged_by)
       VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
      [id, family_id, elderly_id || null, category_id, amount, currency, expense_date, description, receipt_url || null, req.user.id]
    );

    return success(res, { id, amount, description }, 'Expense recorded successfully', 201);
  } catch (err) {
    return error(res, 'Failed to add expense', 500, err.message);
  }
}

/**
 * Get Monthly Expense Summary
 */
async function getMonthlySummary(req, res) {
  try {
    const { family_id } = req.query;
    if (!family_id) return error(res, 'family_id is required', 400);

    const breakdown = await query(
      `SELECT ec.name, SUM(e.amount) as total_amount, ec.icon
       FROM expenses e
       JOIN expense_categories ec ON ec.id = e.category_id
       WHERE e.family_id = ? AND MONTH(e.expense_date) = MONTH(CURDATE()) AND YEAR(e.expense_date) = YEAR(CURDATE())
       GROUP BY ec.name, ec.icon`,
      [family_id]
    );

    const total = breakdown.reduce((sum, item) => sum + parseFloat(item.total_amount || 0), 0);

    return success(res, {
      currentMonthTotal: total,
      breakdown
    });
  } catch (err) {
    return error(res, 'Failed to compute monthly summary', 500, err.message);
  }
}

module.exports = {
  getCategories,
  getExpenses,
  addExpense,
  getMonthlySummary
};
