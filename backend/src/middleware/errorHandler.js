const { error } = require('../utils/apiResponse');

function errorHandler(err, req, res, next) {
  console.error('[Unhandled Server Error]', err);

  // MySQL specific errors
  if (err.code === 'ER_DUP_ENTRY') {
    return error(res, 'A record with this information already exists', 409, err.sqlMessage);
  }

  if (err.code === 'ER_NO_REFERENCED_ROW_2') {
    return error(res, 'Referenced parent record does not exist', 400, err.sqlMessage);
  }

  const statusCode = err.statusCode || 500;
  const message = err.message || 'Internal Server Error';

  return error(res, message, statusCode, process.env.NODE_ENV === 'development' ? err.stack : undefined);
}

module.exports = errorHandler;
