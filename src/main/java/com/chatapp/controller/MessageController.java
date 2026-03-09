package com.chatapp.controller;

import com.chatapp.dto.MessageResponse;
import com.chatapp.dto.SendMessageRequest;
import com.chatapp.model.Message;
import com.chatapp.service.MessageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for message operations.
 * Provides endpoints for sending and retrieving messages in chat rooms.
 */
@RestController
@RequestMapping("/api/chatapp/chatrooms/{roomId}/messages")
public class MessageController {
    
    private final MessageService messageService;
    
    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }
    
    /**
     * Sends a message to a chat room.
     * POST /api/chatapp/chatrooms/{roomId}/messages
     *
     * @param roomId the unique identifier of the chat room
     * @param request the request containing participant name and message text
     * @return MessageResponse with HTTP 201 Created
     */
    @PostMapping
    public ResponseEntity<MessageResponse> sendMessage(
            @PathVariable String roomId,
            @Valid @RequestBody SendMessageRequest request) {
        
        messageService.sendMessage(roomId, request.getParticipant(), request.getMessage());
        
        // Create a Message object for the response
        Message message = new Message(request.getParticipant(), request.getMessage());
        
        MessageResponse response = new MessageResponse(roomId, message, true);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Retrieves recent messages from a chat room.
     * GET /api/chatapp/chatrooms/{roomId}/messages?limit=10
     *
     * @param roomId the unique identifier of the chat room
     * @param limit the maximum number of messages to retrieve (default 10)
     * @return List of Message objects with HTTP 200 OK
     */
    @GetMapping
    public ResponseEntity<List<Message>> getMessages(
            @PathVariable String roomId,
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        
        List<Message> messages = messageService.getRecentMessages(roomId, limit);
        
        return ResponseEntity.ok(messages);
    }
}
