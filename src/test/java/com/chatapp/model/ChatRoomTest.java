package com.chatapp.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the ChatRoom model.
 */
class ChatRoomTest {
    
    @Test
    void shouldCreateChatRoomWithAllFields() {
        // Given
        String roomId = "test-room-id";
        String roomName = "Test Room";
        LocalDateTime createdAt = LocalDateTime.now();
        
        // When
        ChatRoom chatRoom = new ChatRoom(roomId, roomName, createdAt);
        
        // Then
        assertEquals(roomId, chatRoom.getRoomId());
        assertEquals(roomName, chatRoom.getRoomName());
        assertEquals(createdAt, chatRoom.getCreatedAt());
    }
    
    @Test
    void shouldCreateChatRoomWithDefaultConstructor() {
        // When
        ChatRoom chatRoom = new ChatRoom();
        
        // Then
        assertNotNull(chatRoom);
        assertNull(chatRoom.getRoomId());
        assertNull(chatRoom.getRoomName());
        assertNull(chatRoom.getCreatedAt());
    }
    
    @Test
    void shouldSetFieldsUsingSetters() {
        // Given
        ChatRoom chatRoom = new ChatRoom();
        String roomId = "room-123";
        String roomName = "My Room";
        LocalDateTime createdAt = LocalDateTime.now();
        
        // When
        chatRoom.setRoomId(roomId);
        chatRoom.setRoomName(roomName);
        chatRoom.setCreatedAt(createdAt);
        
        // Then
        assertEquals(roomId, chatRoom.getRoomId());
        assertEquals(roomName, chatRoom.getRoomName());
        assertEquals(createdAt, chatRoom.getCreatedAt());
    }
    
    @Test
    void shouldBeEqualWhenAllFieldsMatch() {
        // Given
        String roomId = "room-1";
        String roomName = "Room One";
        LocalDateTime createdAt = LocalDateTime.of(2024, 1, 15, 10, 30);
        
        ChatRoom room1 = new ChatRoom(roomId, roomName, createdAt);
        ChatRoom room2 = new ChatRoom(roomId, roomName, createdAt);
        
        // Then
        assertEquals(room1, room2);
        assertEquals(room1.hashCode(), room2.hashCode());
    }
    
    @Test
    void shouldNotBeEqualWhenFieldsDiffer() {
        // Given
        LocalDateTime createdAt = LocalDateTime.now();
        ChatRoom room1 = new ChatRoom("room-1", "Room One", createdAt);
        ChatRoom room2 = new ChatRoom("room-2", "Room Two", createdAt);
        
        // Then
        assertNotEquals(room1, room2);
    }
    
    @Test
    void shouldHandleNullInEquals() {
        // Given
        ChatRoom room = new ChatRoom("room-1", "Room One", LocalDateTime.now());
        
        // Then
        assertNotEquals(room, null);
    }
    
    @Test
    void shouldBeEqualToItself() {
        // Given
        ChatRoom room = new ChatRoom("room-1", "Room One", LocalDateTime.now());
        
        // Then
        assertEquals(room, room);
    }
    
    @Test
    void shouldGenerateToString() {
        // Given
        String roomId = "room-1";
        String roomName = "Test Room";
        LocalDateTime createdAt = LocalDateTime.of(2024, 1, 15, 10, 30);
        ChatRoom room = new ChatRoom(roomId, roomName, createdAt);
        
        // When
        String result = room.toString();
        
        // Then
        assertTrue(result.contains(roomId));
        assertTrue(result.contains(roomName));
        assertTrue(result.contains("ChatRoom"));
    }
}
