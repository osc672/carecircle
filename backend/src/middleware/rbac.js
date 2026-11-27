const { query } = require('../config/database');
const { error } = require('../utils/apiResponse');

/**
 * Require specific user role(s)
 * @param  {...string} roles Allowed roles ('admin', 'senior', 'family_member', 'caregiver')
 */
function requireRole(...roles) {
  return (req, res, next) => {
    if (!req.user) {
      return error(res, 'Unauthorized', 401);
    }

    if (req.user.role === 'admin') {
      return next(); // Admin always bypasses role checks
    }

    if (!roles.includes(req.user.role)) {
      return error(res, `Forbidden: Requires one of [${roles.join(', ')}] role`, 403);
    }

    next();
  };
}

/**
 * Require user to be an active member of the specified family circle
 */
function requireFamilyAccess(familyIdParam = 'familyId') {
  return async (req, res, next) => {
    try {
      const familyId = req.params[familyIdParam] || req.body[familyIdParam] || req.query[familyIdParam];

      if (!familyId) {
        return error(res, 'Family ID is required', 400);
      }

      if (req.user.role === 'admin') {
        req.familyMember = { role: 'admin', can_manage_medicines: true, can_view_health: true, can_manage_appointments: true, can_receive_sos: true, can_manage_finances: true };
        return next();
      }

      const rows = await query(
        `SELECT fm.role, fm.is_primary_elderly, fm.status,
                fp.can_manage_medicines, fp.can_view_health, fp.can_manage_appointments, 
                fp.can_receive_sos, fp.can_manage_finances
         FROM family_members fm
         LEFT JOIN family_permissions fp ON fp.family_id = fm.family_id AND fp.user_id = fm.user_id
         WHERE fm.family_id = ? AND fm.user_id = ? AND fm.status = 'active'`,
        [familyId, req.user.id]
      );

      if (rows.length === 0) {
        return error(res, 'Access denied: You are not a member of this Family Circle', 403);
      }

      req.familyMember = rows[0];
      req.familyId = familyId;
      next();
    } catch (err) {
      return error(res, 'Failed to verify family access permission', 500, err.message);
    }
  };
}

module.exports = {
  requireRole,
  requireFamilyAccess
};
