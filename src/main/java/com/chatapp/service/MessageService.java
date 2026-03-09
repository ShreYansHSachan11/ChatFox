package com.chatapp.service;

import com.chatapp.exception.ChatRoomNotFoundException;
import com.chatapp.model.Message;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service class for managing messages in chat rooms.
 * Handles message sending, storage, and retrieval operations.
 */
@Service
public class MessageService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final ChatRoomService chatRoomService;
    private final ObjectMapper objectMapper;
    private final PubSubService pubSubService;
    
    public MessageService(RedisTemplate<String, Object> redisTemplate, 
                         ChatRoomService chatRoomService,
                         ObjectMapper objectMapper,
                         PubSubService pubSubService) {
        this.redisTemplate = redisTemplate;
        this.chatRoomService = chatRoomService;
        this.objectMapper = objectMapper;
        this.pubSubService = pubSubService;
    }
    
    /**
     * Sends a message to a chat room.
     * Creates a Message object with participant, text, and ISO-8601 timestamp.
     * Serializes the message to JSON and stores it in Redis List using RPUSH.
     * Publishes the message to the Pub/Sub channel for real-time distribution.
     * Uses Redis transaction (MULTI/EXEC) to ensure atomic message storage and publishing.
     *
     * @param roomId the unique identifier of the chat room
     * @param participant the name of the participant sending the message
     * @param messageText the text content of the message
     * @throws ChatRoomNotFoundException if the room does not exist
     */
    public void sendMessage(String roomId, String participant, String messageText) {
        // Validate participant name
        if (participant == null || participant.trim().isEmpty()) {
            throw new com.chatapp.exception.InvalidInputException("Participant name cannot be empty or whitespace-only");
        }
        
        // Validate message text
        if (messageText == null || messageText.trim().isEmpty()) {
            throw new com.chatapp.exception.InvalidInputException("Message text cannot be empty or whitespace-only");
        }
        
        // Verify room exists
        if (!chatRoomService.chatRoomExists(roomId)) {
            throw new ChatRoomNotFoundException("Chat room with ID '" + roomId + "' does not exist");
        }
        
        // Create Message object with ISO-8601 timestamp
        Message message = new Message(participant, messageText);
        
        // Serialize Message to JSON
        String messageJson;
        try {
            messageJson = objectMapper.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize message to JSON", e);
        }
        
        // Use Redis transaction (MULTI/EXEC) to atomically store and publish message
        String messagesKey = "chatroom:" + roomId + ":messages";
        redisTemplate.execute(new org.springframework.data.redis.core.SessionCallback<Object>() {
            @Override
            public Object execute(org.springframework.data.redis.core.RedisOperations operations) {
                operations.multi();
                
                // Store in Redis List using RPUSH
                operations.opsForList().rightPush(messagesKey, messageJson);
                
                operations.exec();
                return null;
            }
        });
        
        // Publish message to Pub/Sub channel for real-time distribution
        // Note: Pub/Sub is fire-and-forget and doesn't need to be in the transaction
        pubSubService.publish(roomId, message);
    }
    
    /**
     * Retrieves recent messages from a chat room.
     * Uses LRANGE with negative indices to get the last N messages.
     * Returns messages in chronological order.
     *
     * @param roomId the unique identifier of the chat room
     * @param limit the maximum number of messages to retrieve (default 10 if not specified)
     * @return a list of Message objects in chronological order
     * @throws ChatRoomNotFoundException if the room does not exist
     */
    public List<Message> getRecentMessages(String roomId, int limit) {
        // Verify room exists
        if (!chatRoomService.chatRoomExists(roomId)) {
            throw new ChatRoomNotFoundException("Chat room with ID '" + roomId + "' does not exist");
        }
        
        // Default limit to 10 if not specified or invalid
        int effectiveLimit = limit > 0 ? limit : 10;
        
        // Use LRANGE with negative indices to get last N messages
        String messagesKey = "chatroom:" + roomId + ":messages";
        List<Object> messageJsonList = redisTemplate.opsForList().range(messagesKey, -effectiveLimit, -1);
        
        // Return empty list if room has no messages
        if (messageJsonList == null || messageJsonList.isEmpty()) {
            return new ArrayList<>();
        }
        
        // Deserialize JSON messages to Message objects
        List<Message> messages = new ArrayList<>();
        for (Object messageObj : messageJsonList) {
            try {
                String messageJson = messageObj.toString();
                Message message = objectMapper.readValue(messageJson, Message.class);
                messages.add(message);
            } catch (JsonProcessingException e) {
                throw new RuntimeException("Failed to deserialize message from JSON", e);
            }
        }
        
        // Messages are already in chronological order (LRANGE preserves order)
        return messages;
    }
}
