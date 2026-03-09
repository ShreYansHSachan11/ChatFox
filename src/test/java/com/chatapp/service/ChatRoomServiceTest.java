package com.chatapp.service;

import com.chatapp.exception.DuplicateRoomNameException;
import com.chatapp.exception.InvalidInputException;
import com.chatapp.model.ChatRoom;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for ChatRoomService.
 * Tests room creation, duplicate name detection, and Redis data structure initialization.
 */
@SpringBootTest
@ActiveProfiles("test")
class ChatRoomServiceTest {
    
    @Autowired
    private ChatRoomService chatRoomService;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    @AfterEach
    void cleanup() {
        // Clean up all test data from Redis
        Set<String> keys = redisTemplate.keys("chatroom:*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }
    
    @Test
    void shouldCreateChatRoomWithUniqueId() {
        // When
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // Then
        assertNotNull(room);
        assertNotNull(room.getRoomId());
        assertEquals("Test Room", room.getRoomName());
        assertNotNull(room.getCreatedAt());
    }
    
    @Test
    void shouldStoreRoomMetadataInRedisHash() {
        // When
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // Then
        String roomKey = "chatroom:" + room.getRoomId();
        assertTrue(redisTemplate.hasKey(roomKey));
        
        Object name = redisTemplate.opsForHash().get(roomKey, "name");
        Object createdAt = redisTemplate.opsForHash().get(roomKey, "createdAt");
        
        assertNotNull(name);
        assertNotNull(createdAt);
        assertEquals("Test Room", name.toString());
    }
    
    @Test
    void shouldInitializeEmptyParticipantsSet() {
        // When
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // Then
        String participantsKey = "chatroom:" + room.getRoomId() + ":participants";
        // Redis Sets don't exist until first element is added, so we check size
        Long size = redisTemplate.opsForSet().size(participantsKey);
        assertEquals(0, size != null ? size : 0);
    }
    
    @Test
    void shouldInitializeEmptyMessagesList() {
        // When
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // Then
        String messagesKey = "chatroom:" + room.getRoomId() + ":messages";
        // Redis Lists don't exist until first element is added, so we check size
        Long size = redisTemplate.opsForList().size(messagesKey);
        assertEquals(0, size != null ? size : 0);
    }
    
    @Test
    void shouldThrowExceptionForDuplicateRoomName() {
        // Given
        chatRoomService.createChatRoom("Duplicate Room");
        
        // When & Then
        assertThrows(DuplicateRoomNameException.class, () -> {
            chatRoomService.createChatRoom("Duplicate Room");
        });
    }
    
    @Test
    void shouldThrowExceptionForEmptyRoomName() {
        // When & Then
        assertThrows(InvalidInputException.class, () -> {
            chatRoomService.createChatRoom("");
        });
    }
    
    @Test
    void shouldThrowExceptionForNullRoomName() {
        // When & Then
        assertThrows(InvalidInputException.class, () -> {
            chatRoomService.createChatRoom(null);
        });
    }
    
    @Test
    void shouldThrowExceptionForWhitespaceOnlyRoomName() {
        // When & Then
        assertThrows(InvalidInputException.class, () -> {
            chatRoomService.createChatRoom("   ");
        });
    }
    
    @Test
    void shouldTrimRoomNameWhitespace() {
        // When
        ChatRoom room = chatRoomService.createChatRoom("  Test Room  ");
        
        // Then
        assertEquals("Test Room", room.getRoomName());
        
        String roomKey = "chatroom:" + room.getRoomId();
        Object name = redisTemplate.opsForHash().get(roomKey, "name");
        assertEquals("Test Room", name.toString());
    }
    
    @Test
    void shouldAllowMultipleRoomsWithDifferentNames() {
        // When
        ChatRoom room1 = chatRoomService.createChatRoom("Room 1");
        ChatRoom room2 = chatRoomService.createChatRoom("Room 2");
        ChatRoom room3 = chatRoomService.createChatRoom("Room 3");
        
        // Then
        assertNotNull(room1.getRoomId());
        assertNotNull(room2.getRoomId());
        assertNotNull(room3.getRoomId());
        assertNotEquals(room1.getRoomId(), room2.getRoomId());
        assertNotEquals(room2.getRoomId(), room3.getRoomId());
    }
    
    @Test
    void chatRoomExistsShouldReturnTrueForExistingRoom() {
        // Given
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // When
        boolean exists = chatRoomService.chatRoomExists(room.getRoomId());
        
        // Then
        assertTrue(exists);
    }
    
    @Test
    void chatRoomExistsShouldReturnFalseForNonExistentRoom() {
        // When
        boolean exists = chatRoomService.chatRoomExists("non-existent-id");
        
        // Then
        assertFalse(exists);
    }
    
    @Test
    void shouldAddParticipantToRoom() {
        // Given
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // When
        chatRoomService.joinChatRoom(room.getRoomId(), "Alice");
        
        // Then
        String participantsKey = "chatroom:" + room.getRoomId() + ":participants";
        Set<Object> participants = redisTemplate.opsForSet().members(participantsKey);
        
        assertNotNull(participants);
        assertEquals(1, participants.size());
        assertTrue(participants.contains("Alice"));
    }
    
    @Test
    void shouldHandleIdempotentJoins() {
        // Given
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // When - join the same room multiple times
        chatRoomService.joinChatRoom(room.getRoomId(), "Alice");
        chatRoomService.joinChatRoom(room.getRoomId(), "Alice");
        chatRoomService.joinChatRoom(room.getRoomId(), "Alice");
        
        // Then - participant should appear only once
        String participantsKey = "chatroom:" + room.getRoomId() + ":participants";
        Set<Object> participants = redisTemplate.opsForSet().members(participantsKey);
        
        assertNotNull(participants);
        assertEquals(1, participants.size());
        assertTrue(participants.contains("Alice"));
    }
    
    @Test
    void shouldAddMultipleParticipantsToRoom() {
        // Given
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // When
        chatRoomService.joinChatRoom(room.getRoomId(), "Alice");
        chatRoomService.joinChatRoom(room.getRoomId(), "Bob");
        chatRoomService.joinChatRoom(room.getRoomId(), "Charlie");
        
        // Then
        String participantsKey = "chatroom:" + room.getRoomId() + ":participants";
        Set<Object> participants = redisTemplate.opsForSet().members(participantsKey);
        
        assertNotNull(participants);
        assertEquals(3, participants.size());
        assertTrue(participants.contains("Alice"));
        assertTrue(participants.contains("Bob"));
        assertTrue(participants.contains("Charlie"));
    }
    
    @Test
    void joinChatRoomShouldThrowExceptionForNonExistentRoom() {
        // When & Then
        assertThrows(com.chatapp.exception.ChatRoomNotFoundException.class, () -> {
            chatRoomService.joinChatRoom("non-existent-id", "Alice");
        });
    }
    
    @Test
    void joinChatRoomShouldThrowExceptionForEmptyParticipantName() {
        // Given
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // When & Then
        assertThrows(InvalidInputException.class, () -> {
            chatRoomService.joinChatRoom(room.getRoomId(), "");
        });
    }
    
    @Test
    void joinChatRoomShouldThrowExceptionForNullParticipantName() {
        // Given
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // When & Then
        assertThrows(InvalidInputException.class, () -> {
            chatRoomService.joinChatRoom(room.getRoomId(), null);
        });
    }
    
    @Test
    void joinChatRoomShouldThrowExceptionForWhitespaceOnlyParticipantName() {
        // Given
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // When & Then
        assertThrows(InvalidInputException.class, () -> {
            chatRoomService.joinChatRoom(room.getRoomId(), "   ");
        });
    }
    
    @Test
    void joinChatRoomShouldTrimParticipantNameWhitespace() {
        // Given
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // When
        chatRoomService.joinChatRoom(room.getRoomId(), "  Alice  ");
        
        // Then
        String participantsKey = "chatroom:" + room.getRoomId() + ":participants";
        Set<Object> participants = redisTemplate.opsForSet().members(participantsKey);
        
        assertNotNull(participants);
        assertTrue(participants.contains("Alice"));
        assertFalse(participants.contains("  Alice  "));
    }
    
    @Test
    void shouldGetParticipantsFromRoom() {
        // Given
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        chatRoomService.joinChatRoom(room.getRoomId(), "Alice");
        chatRoomService.joinChatRoom(room.getRoomId(), "Bob");
        
        // When
        Set<String> participants = chatRoomService.getParticipants(room.getRoomId());
        
        // Then
        assertNotNull(participants);
        assertEquals(2, participants.size());
        assertTrue(participants.contains("Alice"));
        assertTrue(participants.contains("Bob"));
    }
    
    @Test
    void shouldReturnEmptySetForRoomWithNoParticipants() {
        // Given
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        
        // When
        Set<String> participants = chatRoomService.getParticipants(room.getRoomId());
        
        // Then
        assertNotNull(participants);
        assertTrue(participants.isEmpty());
    }
    
    @Test
    void getParticipantsShouldThrowExceptionForNonExistentRoom() {
        // When & Then
        assertThrows(com.chatapp.exception.ChatRoomNotFoundException.class, () -> {
            chatRoomService.getParticipants("non-existent-id");
        });
    }
    
    @Test
    void shouldDeleteChatRoomAndAllAssociatedData() {
        // Given
        ChatRoom room = chatRoomService.createChatRoom("Test Room");
        chatRoomService.joinChatRoom(room.getRoomId(), "Alice");
        chatRoomService.joinChatRoom(room.getRoomId(), "Bob");
        
        // Add a message to the room (simulating message storage)
        String messagesKey = "chatroom:" + room.getRoomId() + ":messages";
        redisTemplate.opsForList().rightPush(messagesKey, "{\"participant\":\"Alice\",\"message\":\"Hello\",\"timestamp\":\"2024-01-01T10:00:00Z\"}");
        
        // Verify data exists before deletion
        String roomKey = "chatroom:" + room.getRoomId();
        String participantsKey = "chatroom:" + room.getRoomId() + ":participants";
        assertTrue(redisTemplate.hasKey(roomKey));
        assertTrue(redisTemplate.hasKey(participantsKey));
        assertTrue(redisTemplate.hasKey(messagesKey));
        
        // When
        chatRoomService.deleteChatRoom(room.getRoomId());
        
        // Then - all keys should be deleted
        assertFalse(redisTemplate.hasKey(roomKey));
        assertFalse(redisTemplate.hasKey(participantsKey));
        assertFalse(redisTemplate.hasKey(messagesKey));
    }
    
    @Test
    void deleteChatRoomShouldThrowExceptionForNonExistentRoom() {
        // When & Then
        assertThrows(com.chatapp.exception.ChatRoomNotFoundException.class, () -> {
            chatRoomService.deleteChatRoom("non-existent-id");
        });
    }
    
    @Test
    void shouldDeleteRoomWithNoParticipantsOrMessages() {
        // Given
        ChatRoom room = chatRoomService.createChatRoom("Empty Room");
        
        // Verify room exists
        assertTrue(chatRoomService.chatRoomExists(room.getRoomId()));
        
        // When
        chatRoomService.deleteChatRoom(room.getRoomId());
        
        // Then
        assertFalse(chatRoomService.chatRoomExists(room.getRoomId()));
    }
}
