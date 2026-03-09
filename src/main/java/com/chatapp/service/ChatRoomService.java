package com.chatapp.service;

import com.chatapp.exception.ChatRoomNotFoundException;
import com.chatapp.exception.DuplicateRoomNameException;
import com.chatapp.exception.InvalidInputException;
import com.chatapp.model.ChatRoom;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Service class for managing chat rooms.
 * Handles room creation, participant management, and room deletion.
 */
@Service
public class ChatRoomService {
    
    private final RedisTemplate<String, Object> redisTemplate;
    private final PubSubService pubSubService;
    
    public ChatRoomService(RedisTemplate<String, Object> redisTemplate, @Lazy PubSubService pubSubService) {
        this.redisTemplate = redisTemplate;
        this.pubSubService = pubSubService;
    }
    
    /**
     * Creates a new chat room with the given name.
     * Generates a unique Room_ID using UUID.
     * Uses Redis SADD for atomic duplicate name checking.
     * Initializes all required Redis data structures atomically using Redis transactions (MULTI/EXEC):
     * - Hash: "chatroom:{roomId}" with fields {name, createdAt, roomId}
     * - Set: "chatroom:{roomId}:participants" (empty)
     * - List: "chatroom:{roomId}:messages" (empty)
     *
     * @param roomName the name of the chat room to create
     * @return the created ChatRoom object
     * @throws InvalidInputException if room name is null, empty, or whitespace-only
     * @throws DuplicateRoomNameException if a room with the same name already exists
     */
    public ChatRoom createChatRoom(String roomName) {
        // Validate input
        if (roomName == null || roomName.trim().isEmpty()) {
            throw new InvalidInputException("Room name cannot be empty or whitespace-only");
        }

        String trimmedName = roomName.trim();

        // Use Redis SETNX for atomic duplicate check and room creation
        // Store room names in a separate Set for efficient duplicate checking
        String roomNamesKey = "chatroom:names";

        // Try to add the room name to the Set atomically
        // SADD returns 1 if added, 0 if already exists
        Long added = redisTemplate.opsForSet().add(roomNamesKey, trimmedName);

        if (added == null || added == 0) {
            throw new DuplicateRoomNameException("Chat room with name '" + trimmedName + "' already exists");
        }

        // Generate unique Room_ID
        String roomId = UUID.randomUUID().toString();
        LocalDateTime createdAt = LocalDateTime.now();

        try {
            // Use Redis transaction (MULTI/EXEC) to atomically create all data structures
            redisTemplate.execute(new org.springframework.data.redis.core.SessionCallback<Object>() {
                @Override
                public Object execute(org.springframework.data.redis.core.RedisOperations operations) {
                    operations.multi();
                    
                    // Store room metadata in Redis Hash
                    String roomKey = "chatroom:" + roomId;
                    Map<String, Object> roomMetadata = new HashMap<>();
                    roomMetadata.put("name", trimmedName);
                    roomMetadata.put("createdAt", createdAt.toString());
                    roomMetadata.put("roomId", roomId);
                    operations.opsForHash().putAll(roomKey, roomMetadata);
                    
                    // Initialize empty Set for participants
                    // Redis Sets are created on first add, no need to pre-create
                    
                    // Initialize empty List for messages
                    // Redis Lists are created on first push, no need to pre-create
                    
                    operations.exec();
                    return null;
                }
            });
            
            // Create and return ChatRoom object
            return new ChatRoom(roomId, trimmedName, createdAt);
            
        } catch (Exception e) {
            // Rollback: remove the room name from the Set if room creation failed
            redisTemplate.opsForSet().remove(roomNamesKey, trimmedName);
            throw new RuntimeException("Failed to create chat room", e);
        }
    }

    
    /**
     * Checks if a room name already exists by scanning all existing rooms in Redis.
     *
     * @param roomName the room name to check
     * @return true if a room with this name exists, false otherwise
     */
    private boolean roomNameExists(String roomName) {
        // Scan for all chatroom keys
        Set<String> keys = redisTemplate.keys("chatroom:*");
        if (keys == null || keys.isEmpty()) {
            return false;
        }
        
        // Check each room's name
        for (String key : keys) {
            // Only check room metadata keys (not participants or messages)
            if (!key.contains(":participants") && !key.contains(":messages") && !key.contains(":channel")) {
                Object nameObj = redisTemplate.opsForHash().get(key, "name");
                if (nameObj != null && roomName.equals(nameObj.toString())) {
                    return true;
                }
            }
        }
        
        return false;
    }


    /**
     * Checks if a chat room exists in Redis.
     *
     * @param roomId the unique identifier of the chat room
     * @return true if the room exists, false otherwise
     */
    public boolean chatRoomExists(String roomId) {
        String roomKey = "chatroom:" + roomId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(roomKey));
    }

    /**
     * Adds a participant to a chat room.
     * The operation is idempotent - joining the same room multiple times
     * results in the participant appearing exactly once in the participant Set.
     *
     * @param roomId the unique identifier of the chat room
     * @param participantName the name of the participant joining the room
     * @throws InvalidInputException if participant name is null, empty, or whitespace-only
     * @throws ChatRoomNotFoundException if the room does not exist
     */
    public void joinChatRoom(String roomId, String participantName) {
        // Validate input
        if (participantName == null || participantName.trim().isEmpty()) {
            throw new InvalidInputException("Participant name cannot be empty or whitespace-only");
        }

        // Check if room exists
        if (!chatRoomExists(roomId)) {
            throw new ChatRoomNotFoundException("Chat room with ID '" + roomId + "' does not exist");
        }

        // Add participant to Set (SADD is idempotent)
        String participantsKey = "chatroom:" + roomId + ":participants";
        redisTemplate.opsForSet().add(participantsKey, participantName.trim());
    }

    /**
     * Retrieves all participants in a chat room.
     *
     * @param roomId the unique identifier of the chat room
     * @return a Set of participant names
     * @throws ChatRoomNotFoundException if the room does not exist
     */
    public Set<String> getParticipants(String roomId) {
        // Check if room exists
        if (!chatRoomExists(roomId)) {
            throw new ChatRoomNotFoundException("Chat room with ID '" + roomId + "' does not exist");
        }

        // Get all participants using SMEMBERS
        String participantsKey = "chatroom:" + roomId + ":participants";
        Set<Object> participants = redisTemplate.opsForSet().members(participantsKey);

        // Convert to Set<String>
        if (participants == null) {
            return Set.of();
        }

        return participants.stream()
                .map(Object::toString)
                .collect(java.util.stream.Collectors.toSet());
    }

    /**
     * Deletes a chat room and all associated data from Redis atomically.
     * Uses Redis transaction (MULTI/EXEC) to ensure all deletions happen atomically.
     * Removes the room metadata Hash, participant Set, message List, and room name from the names Set.
     * Unsubscribes all participants from the Pub/Sub channel.
     *
     * @param roomId the unique identifier of the chat room to delete
     * @throws ChatRoomNotFoundException if the room does not exist
     */
    public void deleteChatRoom(String roomId) {
        // Check if room exists
        if (!chatRoomExists(roomId)) {
            throw new ChatRoomNotFoundException("Chat room with ID '" + roomId + "' does not exist");
        }

        // Get room name before deletion for cleanup
        String roomKey = "chatroom:" + roomId;
        Object roomNameObj = redisTemplate.opsForHash().get(roomKey, "name");
        String roomName = roomNameObj != null ? roomNameObj.toString() : null;

        // Unsubscribe all participants from Pub/Sub channel
        pubSubService.unsubscribeAll(roomId);

        // Use Redis transaction (MULTI/EXEC) to atomically delete all data structures
        redisTemplate.execute(new org.springframework.data.redis.core.SessionCallback<Object>() {
            @Override
            public Object execute(org.springframework.data.redis.core.RedisOperations operations) {
                operations.multi();
                
                // Delete Hash: "chatroom:{roomId}"
                operations.delete(roomKey);

                // Delete Set: "chatroom:{roomId}:participants"
                String participantsKey = "chatroom:" + roomId + ":participants";
                operations.delete(participantsKey);

                // Delete List: "chatroom:{roomId}:messages"
                String messagesKey = "chatroom:" + roomId + ":messages";
                operations.delete(messagesKey);

                // Remove room name from the names Set
                if (roomName != null) {
                    operations.opsForSet().remove("chatroom:names", roomName);
                }
                
                operations.exec();
                return null;
            }
        });
    }

}
