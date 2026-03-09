package com.chatapp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request DTO for sending a message to a chat room.
 */
public class SendMessageRequest {
    
    @NotBlank(message = "Participant name must not be blank")
    @Size(min = 1, max = 50, message = "Participant name must be between 1 and 50 characters")
    private String participant;
    
    @NotBlank(message = "Message must not be blank")
    @Size(min = 1, max = 1000, message = "Message must be between 1 and 1000 characters")
    private String message;
    
    public SendMessageRequest() {
    }
    
    public SendMessageRequest(String participant, String message) {
        this.participant = participant;
        this.message = message;
    }
    
    public String getParticipant() {
        return participant;
    }
    
    public void setParticipant(String participant) {
        this.participant = participant;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
}
