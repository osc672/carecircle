const http = require('http');
const express = require('express');
const cors = require('cors');
const helmet = require('helmet');
const morgan = require('morgan');
const dotenv = require('dotenv');
const { Server } = require('socket.io');

dotenv.config();

const { testConnection } = require('./config/database');
const { initScheduler } = require('./jobs/scheduler');
const { apiLimiter } = require('./middleware/rateLimiter');
const errorHandler = require('./middleware/errorHandler');
const apiRoutes = require('./routes');

const app = express();
const server = http.createServer(app);

// Initialize Socket.IO for real-time Family Chat and Instant Alerts
const io = new Server(server, {
  cors: {
    origin: '*',
    methods: ['GET', 'POST']
  }
});

app.set('io', io);

// Security & Standard Middleware
app.use(helmet());
app.use(cors());
app.use(morgan('combined'));
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true, limit: '10mb' }));

// Apply Rate Limiting
app.use('/api', apiLimiter);

// Root route
app.get('/', (req, res) => {
  res.json({
    brand: 'CareCircle',
    tagline: 'Care Today. Together Always.',
    description: 'Production API backend for Elderly Care & Health Management',
    status: 'online',
    version: '1.0.0',
    documentation: '/api/docs'
  });
});

// API Routes
app.use('/api', apiRoutes);

// Centralized Error Handling
app.use(errorHandler);

// Socket.IO Room Management
io.on('connection', (socket) => {
  console.log(`[Socket.IO] Client connected: ${socket.id}`);

  // Join family circle room for emergency alerts & updates
  socket.on('join_family', (familyId) => {
    socket.join(`family_${familyId}`);
    console.log(`[Socket.IO] Client ${socket.id} joined family_${familyId}`);
  });

  // Join specific conversation room for instant chat
  socket.on('join_conversation', (conversationId) => {
    socket.join(`conversation_${conversationId}`);
    console.log(`[Socket.IO] Client ${socket.id} joined conversation_${conversationId}`);
  });

  socket.on('disconnect', () => {
    console.log(`[Socket.IO] Client disconnected: ${socket.id}`);
  });
});

// Startup & Port Binding
const PORT = process.env.PORT || 8080;

server.listen(PORT, async () => {
  console.log('====================================================');
  console.log(`🌟 CareCircle Backend Server running on port ${PORT}`);
  console.log('   Brand: CareCircle');
  console.log('   Tagline: Care Today. Together Always.');
  console.log('====================================================');

  // Verify MySQL Database Connection
  await testConnection();

  // Start Cron Background Scheduler
  initScheduler();
});

module.exports = { app, server };
