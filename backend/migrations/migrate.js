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
    if (process.env.DATABASE_URL) {
      connectionConfig = {
        uri: process.env.DATABASE_URL,
        multipleStatements: true,
        ssl: { rejectUnauthorized: false }
      };
    } else {
      connectionConfig = {
        host: process.env.DB_HOST || '127.0.0.1',
        port: parseInt(process.env.DB_PORT || '3307', 10),
        user: process.env.DB_USER || 'root',
        password: process.env.DB_PASSWORD || '',
        multipleStatements: true
      };
    }

    connection = await mysql.createConnection(connectionConfig);
    console.log(`[Migration] Connected to MySQL server on port ${process.env.DB_PORT || 3307}.`);

    // Ensure database exists
    await connection.query(`CREATE DATABASE IF NOT EXISTS ${process.env.DB_NAME || 'carecircle'} CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`);
    await connection.query(`USE ${process.env.DB_NAME || 'carecircle'};`);

    // 1. Run schema.sql
    const schemaPath = path.resolve(__dirname, '../../database/schema.sql');
    if (fs.existsSync(schemaPath)) {
      console.log(`[Migration] Executing: ${schemaPath}`);
      const schemaSql = fs.readFileSync(schemaPath, 'utf8');
      await connection.query(schemaSql);
      console.log('✅ [Migration] Schema migration completed successfully!');
    }

    // 2. Run seed.sql if requested
    if (isSeed) {
      const seedPath = path.resolve(__dirname, '../../database/seed.sql');
      if (fs.existsSync(seedPath)) {
        console.log(`[Migration] Seeding initial data from: ${seedPath}`);
        const seedSql = fs.readFileSync(seedPath, 'utf8');
        await connection.query(seedSql);
        console.log('✅ [Migration] Database seeded successfully with test accounts, medicines, and family circle!');
      }
    }
  } catch (error) {
    console.error('❌ [Migration Failed]:', error.message);
    process.exit(1);
  } finally {
    if (connection) await connection.end();
  }
}

runMigrations();
