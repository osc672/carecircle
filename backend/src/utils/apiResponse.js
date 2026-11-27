// Standardized CareCircle API Response Utility

function success(res, data = null, message = 'Success', statusCode = 200) {
  return res.status(statusCode).json({
    success: true,
    message,
    data,
    timestamp: new Date().toISOString()
  });
}

function error(res, message = 'An error occurred', statusCode = 500, details = null) {
  return res.status(statusCode).json({
    success: false,
    message,
    details,
    timestamp: new Date().toISOString()
  });
}

function paginated(res, items = [], page = 1, limit = 20, total = 0, message = 'Success') {
  return res.status(200).json({
    success: true,
    message,
    data: {
      items,
      pagination: {
        page: parseInt(page, 10),
        limit: parseInt(limit, 10),
        total: parseInt(total, 10),
        totalPages: Math.ceil(total / limit)
      }
    },
    timestamp: new Date().toISOString()
  });
}

module.exports = {
  success,
  error,
  paginated
};
