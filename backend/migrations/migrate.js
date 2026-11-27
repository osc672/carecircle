const fs = require('fs');
const path = require('path');
const mysql = require('mysql2/promise');
const dotenv = require('dotenv');

dotenv.config();

async function runMigrations() {
  const isSeed = process.argv.includes('--seed');
  console.log(`[Migration] Starting CareCircle Database ${isSeed ? 'Schema & Seed' : 'Schema'} Migration...`);

  let connection;
  try {
    let connectionConfig;
    let dbUrl = process.env.DATABASE_URL || process.env.MYSQL_URL;

    // Ignore placeholder/dummy URL if suggested by .env.example
    if (dbUrl && (dbUrl.includes('containers-us-west-1.railway.app') || dbUrl.includes(':password@'))) {
      dbUrl = process.env.MYSQL_URL || null;
    }

    if (dbUrl) {
      connectionConfig = {
        uri: dbUrl,
        multipleStatements: true,
        connectTimeout: 15000
      };
      const isInternal = dbUrl.includes('railway.internal') || dbUrl.includes('localhost') || dbUrl.includes('127.0.0.1');
      if (process.env.DB_SSL === 'true' || (dbUrl.includes('rlwy.net') && !isInternal)) {
        connectionConfig.ssl = { rejectUnauthorized: false };
      }
    } else {
      connectionConfig = {
        host: process.env.MYSQLHOST || process.env.DB_HOST || '127.0.0.1',
        port: parseInt(process.env.MYSQLPORT || process.env.DB_PORT || '3307', 10),
        user: process.env.MYSQLUSER || process.env.DB_USER || 'root',
        password: process.env.MYSQLPASSWORD || process.env.DB_PASSWORD || '',
        database: process.env.MYSQLDATABASE || process.env.DB_NAME || 'carecircle',
        multipleStatements: true
      };
    }

    connection = await mysql.createConnection(connectionConfig);
    console.log('[Migration] Connected to MySQL database.');

    // Look for schema.sql in multiple possible locations
    const candidateSchemaPaths = [
      path.resolve(__dirname, '../../database/schema.sql'),
      path.resolve(__dirname, '../database/schema.sql'),
      path.resolve(__dirname, './schema.sql')
    ];

    let schemaPath = candidateSchemaPaths.find(p => fs.existsSync(p));

    if (schemaPath) {
      console.log(`[Migration] Executing: ${schemaPath}`);
      const schemaSql = fs.readFileSync(schemaPath, 'utf8');
      await connection.query(schemaSql);
      console.log('✅ [Migration] Schema migration completed successfully!');
    } else {
      console.error('[Migration Error] schema.sql not found in candidate paths');
    }

    // Look for seed.sql
    if (isSeed) {
      const candidateSeedPaths = [
        path.resolve(__dirname, '../../database/seed.sql'),
        path.resolve(__dirname, '../database/seed.sql'),
        path.resolve(__dirname, './seed.sql')
      ];

      let seedPath = candidateSeedPaths.find(p => fs.existsSync(p));
      if (seedPath) {
        console.log(`[Migration] Seeding initial data from: ${seedPath}`);
        const seedSql = fs.readFileSync(seedPath, 'utf8');
        await connection.query(seedSql);
        console.log('✅ [Migration] Database seeded successfully with test accounts!');
      }
    }
  } catch (error) {
    console.error('❌ [Migration Failed]:', error.message);
    throw error;
  } finally {
    if (connection) await connection.end();
  }
}

// Export for automatic server boot initialization
module.exports = { runMigrations };

if (require.main === module) {
  runMigrations();
}
