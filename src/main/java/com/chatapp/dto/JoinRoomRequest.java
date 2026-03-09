package com.chatapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for joining a chat room.
 */
public class JoinRoomRequest {
    
    @NotBlank(message = "Participant name must not be blank")
    @Size(min = 1, max = 50, message = "Participant name must be between 1 and 50 characters")
    private String participantName;
    
    public JoinRoomRequest() {
    }
    
    public JoinRoomRequest(String participantName) {
        this.participantName = participantName;
    }
    
    public String getParticipantName() {
        return participantName;
    }
    
    public void setParticipantName(String participantName) {
        this.participantName = participantName;
    }
}
