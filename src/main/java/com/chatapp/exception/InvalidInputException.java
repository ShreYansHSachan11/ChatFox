package com.chatapp.exception;

/**
 * Exception thrown when invalid input is provided to API endpoints.
 * This exception is used for validation errors such as empty or malformed input.
 */
public class InvalidInputException extends RuntimeException {
    
    public InvalidInputException(String message) {
        super(message);
    }
    
    public InvalidInputException(String message, Throwable cause) {
        super(message, cause);
    }
}
