package com.chatapp.exception;

import com.chatapp.dto.ErrorResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for GlobalExceptionHandler.
 * Validates that exceptions are mapped to correct HTTP status codes and error responses.
 */
class GlobalExceptionHandlerTest {
    
    private GlobalExceptionHandler exceptionHandler;
    private WebRequest webRequest;
    
    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/chatapp/chatrooms/test-room-id");
        webRequest = new ServletWebRequest(request);
    }
    
    @Test
    void handleChatRoomNotFoundException_ShouldReturn404() {
        // Given
        ChatRoomNotFoundException exception = new ChatRoomNotFoundException("Room not found");
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleChatRoomNotFoundException(exception, webRequest);
        
        // Then
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(404, response.getBody().getStatus());
        assertEquals("Not Found", response.getBody().getError());
        assertEquals("Room not found", response.getBody().getMessage());
        assertEquals("/api/chatapp/chatrooms/test-room-id", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());
    }
    
    @Test
    void handleDuplicateRoomNameException_ShouldReturn409() {
        // Given
        DuplicateRoomNameException exception = new DuplicateRoomNameException("Room name already exists");
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleDuplicateRoomNameException(exception, webRequest);
        
        // Then
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(409, response.getBody().getStatus());
        assertEquals("Conflict", response.getBody().getError());
        assertEquals("Room name already exists", response.getBody().getMessage());
        assertEquals("/api/chatapp/chatrooms/test-room-id", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());
    }
    
    @Test
    void handleInvalidInputException_ShouldReturn400() {
        // Given
        InvalidInputException exception = new InvalidInputException("Invalid input provided");
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleInvalidInputException(exception, webRequest);
        
        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(400, response.getBody().getStatus());
        assertEquals("Bad Request", response.getBody().getError());
        assertEquals("Invalid input provided", response.getBody().getMessage());
        assertEquals("/api/chatapp/chatrooms/test-room-id", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());
    }
    
    @Test
    void handleGlobalException_ShouldReturn500() {
        // Given
        Exception exception = new RuntimeException("Unexpected error");
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleGlobalException(exception, webRequest);
        
        // Then
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().getStatus());
        assertEquals("Internal Server Error", response.getBody().getError());
        assertEquals("An unexpected error occurred", response.getBody().getMessage());
        assertEquals("/api/chatapp/chatrooms/test-room-id", response.getBody().getPath());
        assertNotNull(response.getBody().getTimestamp());
    }
    
    @Test
    void errorResponse_ShouldContainAllRequiredFields() {
        // Given
        ChatRoomNotFoundException exception = new ChatRoomNotFoundException("Test message");
        
        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleChatRoomNotFoundException(exception, webRequest);
        ErrorResponse errorResponse = response.getBody();
        
        // Then
        assertNotNull(errorResponse);
        assertNotNull(errorResponse.getTimestamp(), "Timestamp should not be null");
        assertTrue(errorResponse.getStatus() > 0, "Status should be a valid HTTP status code");
        assertNotNull(errorResponse.getError(), "Error should not be null");
        assertNotNull(errorResponse.getMessage(), "Message should not be null");
        assertNotNull(errorResponse.getPath(), "Path should not be null");
    }
}
