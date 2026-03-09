package com.chatapp.dto;

import java.time.LocalDateTime;

/**
 * Response DTO for chat room operations.
 */
public class ChatRoomResponse {
    
    private String roomId;
    private String roomName;
    private LocalDateTime createdAt;
    
    public ChatRoomResponse() {
    }
    
    public ChatRoomResponse(String roomId, String roomName, LocalDateTime createdAt) {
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
}
