package com.chatapp.dto;

/**
 * Response DTO for joining a chat room.
 */
public class JoinRoomResponse {
    
    private String roomId;
    private String participantName;
    private boolean success;
    
    public JoinRoomResponse() {
    }
    
    public JoinRoomResponse(String roomId, String participantName, boolean success) {
        this.roomId = roomId;
        this.participantName = participantName;
        this.success = success;
    }
    
    public String getRoomId() {
        return roomId;
    }
    
    public void setRoomId(String roomId) {
        this.roomId = roomId;
    }
    
    public String getParticipantName() {
        return participantName;
    }
    
    public void setParticipantName(String participantName) {
        this.participantName = participantName;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
}
