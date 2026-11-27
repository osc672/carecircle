const express = require('express');
const router = express.Router();
const chatController = require('../controllers/chatController');
const { authenticate } = require('../middleware/auth');

router.use(authenticate);

router.get('/conversations', chatController.getConversations);
router.get('/conversations/:conversation_id/messages', chatController.getMessages);
router.post('/conversations/:conversation_id/messages', chatController.sendMessage);

module.exports = router;
