package com.chatapp.model;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Represents a chat room in the Redis chat application.
 * Each chat room has a unique ID, a name, and a creation timestamp.
 */
public class ChatRoom {
    
    private String roomId;
    private String roomName;
    private LocalDateTime createdAt;
    
    /**
     * Default constructor for serialization frameworks.
     */
    public ChatRoom() {
    }
    
    /**
     * Constructor with all fields.
     *
     * @param roomId the unique identifier for the chat room
     * @param roomName the name of the chat room
     * @param createdAt the timestamp when the room was created
     */
    public ChatRoom(String roomId, String roomName, LocalDateTime createdAt) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.createdAt = createdAt;
    }
    
    public String getRoomId() {
        return roomId;
    }
    
    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }
    
    public String getRoomName() {
        return roomName;
    }
    
    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ChatRoom chatRoom = (ChatRoom) o;
        return Objects.equals(roomId, chatRoom.roomId) &&
               Objects.equals(roomName, chatRoom.roomName) &&
               Objects.equals(createdAt, chatRoom.createdAt);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(roomId, roomName, createdAt);
    }
    
    @Override
    public String toString() {
        return "ChatRoom{" +
               "roomId='" + roomId + '\'' +
               ", roomName='" + roomName + '\'' +
               ", createdAt=" + createdAt +
               '}';
    }
}
