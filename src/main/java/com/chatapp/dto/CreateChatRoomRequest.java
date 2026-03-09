package com.chatapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for creating a new chat room.
 */
public class CreateChatRoomRequest {
    
    @NotBlank(message = "Room name must not be blank")
    @Size(min = 1, max = 100, message = "Room name must be between 1 and 100 characters")
    private String roomName;
    
    public CreateChatRoomRequest() {
    }
    
    public CreateChatRoomRequest(String roomName) {
        this.roomName = roomName;
    }
    
    public String getRoomName() {
        return roomName;
    }
    
    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }
}
