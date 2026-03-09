package com.chatapp.exception;

/**
 * Exception thrown when a chat room is not found.
 * This exception is used when operations are attempted on non-existent chat rooms.
 */
public class ChatRoomNotFoundException extends RuntimeException {
    
    public ChatRoomNotFoundException(String message) {
        super(message);
    }
    
    public ChatRoomNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
