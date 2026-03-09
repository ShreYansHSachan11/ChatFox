package com.chatapp.dto;

import com.chatapp.model.Message;

/**
 * Response DTO for message operations.
 */
public class MessageResponse {
    
    private String roomId;
    private Message message;
    private boolean published;
    
    public MessageResponse() {
    }
    
    public MessageResponse(String roomId, Message message, boolean published) {
        this.roomId = roomId;
        this.message = message;
        this.published = published;
    }
    
    public String getRoomId() {
        return roomId;
    }
    
    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }
    
    public Message getMessage() {
        return message;
    }
    
    public void setMessage(Message message) {
        this.message = message;
    }
    
    public boolean isPublished() {
        return published;
    }
    
    public void setPublished(boolean published) {
        this.published = published;
    }
}
