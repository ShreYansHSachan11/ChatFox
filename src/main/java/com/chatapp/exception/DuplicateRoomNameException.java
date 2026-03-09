package com.chatapp.exception;

/**
 * Exception thrown when attempting to create a chat room with a name that already exists.
 * This exception ensures room name uniqueness across the system.
 */
public class DuplicateRoomNameException extends RuntimeException {
    
    public DuplicateRoomNameException(String message) {
        super(message);
    }
    
    public DuplicateRoomNameException(String message, Throwable cause) {
        super(message, cause);
    }
}
