const { v4: uuidv4 } = require('uuid');
const { query } = require('../config/database');
const { success, error } = require('../utils/apiResponse');

/**
 * Get Family Conversations
 */
async function getConversations(req, res) {
  try {
    const { family_id } = req.query;
    if (!family_id) return error(res, 'family_id is required', 400);

    const convs = await query(
      `SELECT c.*, 
              (SELECT message_text FROM messages WHERE conversation_id = c.id ORDER BY created_at DESC LIMIT 1) as last_message,
              (SELECT created_at FROM messages WHERE conversation_id = c.id ORDER BY created_at DESC LIMIT 1) as last_message_at
       FROM conversations c
       WHERE c.family_id = ?`,
      [family_id]
    );

    return success(res, convs);
  } catch (err) {
    return error(res, 'Failed to fetch conversations', 500, err.message);
  }
}

/**
 * Get Messages for a Conversation
 */
async function getMessages(req, res) {
  try {
    const { conversation_id } = req.params;
    const messages = await query(
      `SELECT m.*, u.full_name as sender_name, u.profile_image_url as sender_image, u.role as sender_role
       FROM messages m
       JOIN users u ON u.id = m.sender_id
       WHERE m.conversation_id = ?
       ORDER BY m.created_at ASC LIMIT 100`,
      [conversation_id]
    );

    return success(res, messages);
  } catch (err) {
    return error(res, 'Failed to fetch messages', 500, err.message);
  }
}

/**
 * Send Message
 */
async function sendMessage(req, res) {
  try {
    const { conversation_id } = req.params;
    const { message_text, attachment_url, message_type = 'text' } = req.body;

    if (!message_text && !attachment_url) {
      return error(res, 'Message text or attachment is required', 400);
    }

    const id = uuidv4();
    await query(
      `INSERT INTO messages (id, conversation_id, sender_id, message_text, attachment_url, message_type)
       VALUES (?, ?, ?, ?, ?, ?)`,
      [id, conversation_id, req.user.id, message_text || null, attachment_url || null, message_type]
    );

    const [savedMsg] = await query(
      `SELECT m.*, u.full_name as sender_name, u.profile_image_url as sender_image, u.role as sender_role
       FROM messages m
       JOIN users u ON u.id = m.sender_id
       WHERE m.id = ?`,
      [id]
    );

    // If socket.io is accessible via req.app.get('io')
    const io = req.app.get('io');
    if (io) {
      io.to(`conversation_${conversation_id}`).emit('new_message', savedMsg);
    }

    return success(res, savedMsg, 'Message sent', 201);
  } catch (err) {
    return error(res, 'Failed to send message', 500, err.message);
  }
}

module.exports = {
  getConversations,
  getMessages,
  sendMessage
};
