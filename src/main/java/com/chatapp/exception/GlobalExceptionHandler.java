package com.chatapp.exception;

import com.chatapp.dto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Global exception handler for the chat application.
 * Maps custom exceptions to appropriate HTTP status codes and error responses.
 */
@ControllerAdvice
public class GlobalExceptionHandler {
    
    /**
     * Handles ChatRoomNotFoundException and returns HTTP 404.
     */
    @ExceptionHandler(ChatRoomNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleChatRoomNotFoundException(
            ChatRoomNotFoundException ex, WebRequest request) {
        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.NOT_FOUND,
                ex.getMessage(),
                request
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }
    
    /**
     * Handles DuplicateRoomNameException and returns HTTP 409.
     */
    @ExceptionHandler(DuplicateRoomNameException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateRoomNameException(
            DuplicateRoomNameException ex, WebRequest request) {
        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.CONFLICT,
                ex.getMessage(),
                request
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
    }
    
    /**
     * Handles InvalidInputException and returns HTTP 400.
     */
    @ExceptionHandler(InvalidInputException.class)
    public ResponseEntity<ErrorResponse> handleInvalidInputException(
            InvalidInputException ex, WebRequest request) {
        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.BAD_REQUEST,
                ex.getMessage(),
                request
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
    
    /**
     * Handles all other exceptions and returns HTTP 500.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(
            Exception ex, WebRequest request) {
        ErrorResponse errorResponse = createErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "An unexpected error occurred",
                request
        );
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }
    
    /**
     * Creates an ErrorResponse with timestamp, status, error, message, and path.
     */
    private ErrorResponse createErrorResponse(HttpStatus status, String message, WebRequest request) {
        String timestamp = ZonedDateTime.now().format(DateTimeFormatter.ISO_INSTANT);
        String path = request.getDescription(false).replace("uri=", "");
        
        return new ErrorResponse(
                timestamp,
                status.value(),
                status.getReasonPhrase(),
                message,
                path
        );
    }
}
