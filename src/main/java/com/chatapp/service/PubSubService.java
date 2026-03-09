package com.chatapp.service;

import com.chatapp.model.Message;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Service class for managing Redis Pub/Sub operations.
 * Handles subscription management and message publishing for real-time chat functionality.
 */
@Service
public class PubSubService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final RedisMessageListenerContainer messageListenerContainer;
    private final ObjectMapper objectMapper;
    
    // Track subscriptions for each room
    private final Map<String, Map<MessageListener, ChannelTopic>> subscriptions = new ConcurrentHashMap<>();
    
    public PubSubService(RedisTemplate<String, Object> redisTemplate,
                        RedisMessageListenerContainer messageListenerContainer,
                        ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.messageListenerContainer = messageListenerContainer;
        this.objectMapper = objectMapper;
    }
    
    /**
     * Subscribes a listener to a chat room's Pub/Sub channel.
     * Channel naming: "chatroom:{roomId}:channel"
     * Registers the listener with the MessageListenerContainer.
     *
     * @param roomId the unique identifier of the chat room
     * @param listener the MessageListener to subscribe
     */
    public void subscribe(String roomId, MessageListener listener) {
        String channelName = "chatroom:" + roomId + ":channel";
        ChannelTopic topic = new ChannelTopic(channelName);
        
        // Register listener with container
        messageListenerContainer.addMessageListener(listener, topic);
        
        // Track subscription
        subscriptions.computeIfAbsent(roomId, k -> new ConcurrentHashMap<>())
                    .put(listener, topic);
    }
    
    /**
     * Unsubscribes a listener from a chat room's Pub/Sub channel.
     *
     * @param roomId the unique identifier of the chat room
     * @param listener the MessageListener to unsubscribe
     */
    public void unsubscribe(String roomId, MessageListener listener) {
        Map<MessageListener, ChannelTopic> roomSubscriptions = subscriptions.get(roomId);
        if (roomSubscriptions != null) {
            ChannelTopic topic = roomSubscriptions.remove(listener);
            if (topic != null) {
                messageListenerContainer.removeMessageListener(listener, topic);
            }
            
            // Clean up empty room subscription map
            if (roomSubscriptions.isEmpty()) {
                subscriptions.remove(roomId);
            }
        }
    }
    
    /**
     * Publishes a message to a chat room's Pub/Sub channel.
     * Serializes the Message to JSON and publishes to channel: "chatroom:{roomId}:channel"
     *
     * @param roomId the unique identifier of the chat room
     * @param message the Message object to publish
     */
    public void publish(String roomId, Message message) {
        String channelName = "chatroom:" + roomId + ":channel";
        
        // Serialize Message to JSON
        String messageJson;
        try {
            messageJson = objectMapper.writeValueAsString(message);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize message to JSON for publishing", e);
        }
        
        // Publish to channel using PUBLISH
        redisTemplate.convertAndSend(channelName, messageJson);
    }
    
    /**
     * Unsubscribes all participants from a chat room's Pub/Sub channel.
     * This is typically called when a room is deleted.
     *
     * @param roomId the unique identifier of the chat room
     */
    public void unsubscribeAll(String roomId) {
        Map<MessageListener, ChannelTopic> roomSubscriptions = subscriptions.remove(roomId);
        if (roomSubscriptions != null) {
            for (Map.Entry<MessageListener, ChannelTopic> entry : roomSubscriptions.entrySet()) {
                messageListenerContainer.removeMessageListener(entry.getKey(), entry.getValue());
            }
        }
    }
}
