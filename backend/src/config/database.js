const mysql = require('mysql2/promise');
const dotenv = require('dotenv');
dotenv.config();

// Determine configuration from DATABASE_URL, MYSQL_URL or individual env vars
let poolConfig;
let dbUrl = process.env.DATABASE_URL || process.env.MYSQL_URL;

// Ignore placeholder/dummy URL if suggested by .env.example
if (dbUrl && (dbUrl.includes('containers-us-west-1.railway.app') || dbUrl.includes(':password@'))) {
  dbUrl = process.env.MYSQL_URL || null;
}

if (dbUrl) {
  poolConfig = {
    uri: dbUrl,
    waitForConnections: true,
    connectionLimit: parseInt(process.env.DB_POOL_LIMIT || '20', 10),
    queueLimit: 0,
    timezone: '+00:00', // UTC
    dateStrings: true,
    decimalNumbers: true
  };
} else {
  poolConfig = {
    host: process.env.MYSQLHOST || process.env.DB_HOST || 'localhost',
    port: parseInt(process.env.MYSQLPORT || process.env.DB_PORT || '3306', 10),
    user: process.env.MYSQLUSER || process.env.DB_USER || 'root',
    password: process.env.MYSQLPASSWORD || process.env.DB_PASSWORD || '',
    database: process.env.MYSQLDATABASE || process.env.DB_NAME || 'carecircle',
    waitForConnections: true,
    connectionLimit: parseInt(process.env.DB_POOL_LIMIT || '20', 10),
    queueLimit: 0,
    timezone: '+00:00', // UTC
    dateStrings: true,
    decimalNumbers: true
  };
}

// Enable SSL only for public remote proxy connections, not internal railway networks
const isInternal = dbUrl && (dbUrl.includes('railway.internal') || dbUrl.includes('localhost') || dbUrl.includes('127.0.0.1'));
if (process.env.DB_SSL === 'true' || (dbUrl && dbUrl.includes('rlwy.net') && !isInternal)) {
  poolConfig.ssl = { rejectUnauthorized: false };
}

const pool = mysql.createPool(poolConfig);

// Helper to execute query with parameters
async function query(sql, params = []) {
  try {
    const [results] = await pool.execute(sql, params);
    return results;
  } catch (error) {
    console.error(`[DB Query Error] SQL: ${sql}`, error.message);
    throw error;
  }
}

// Transaction wrapper
async function transaction(callback) {
  const connection = await pool.getConnection();
  await connection.beginTransaction();
  try {
    const result = await callback(connection);
    await connection.commit();
    return result;
  } catch (err) {
    await connection.rollback();
    throw err;
  } finally {
    connection.release();
  }
}

// Quick health check
async function testConnection() {
  try {
    const connection = await pool.getConnection();
    console.log('[MySQL] Connected successfully to CareCircle database');
    connection.release();
    return true;
  } catch (err) {
    console.warn(`[MySQL Connection Warning] ${err.message}. Backend will run with fallback mock mode if DB is pending.`);
    return false;
  }
}

module.exports = {
  pool,
  query,
  transaction,
  testConnection
};
