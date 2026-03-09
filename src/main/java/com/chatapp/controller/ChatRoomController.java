package com.chatapp.controller;

import com.chatapp.dto.ChatRoomResponse;
import com.chatapp.dto.CreateChatRoomRequest;
import com.chatapp.dto.JoinRoomRequest;
import com.chatapp.dto.JoinRoomResponse;
import com.chatapp.model.ChatRoom;
import com.chatapp.service.ChatRoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for chat room operations.
 * Provides endpoints for creating, joining, and deleting chat rooms.
 */
@RestController
@RequestMapping("/api/chatapp/chatrooms")
public class ChatRoomController {
    
    private final ChatRoomService chatRoomService;
    
    public ChatRoomController(ChatRoomService chatRoomService) {
        this.chatRoomService = chatRoomService;
    }
    
    /**
     * Creates a new chat room.
     * POST /api/chatapp/chatrooms
     *
     * @param request the request containing the room name
     * @return ChatRoomResponse with HTTP 201 Created
     */
    @PostMapping
    public ResponseEntity<ChatRoomResponse> createChatRoom(@Valid @RequestBody CreateChatRoomRequest request) {
        ChatRoom chatRoom = chatRoomService.createChatRoom(request.getRoomName());
        
        ChatRoomResponse response = new ChatRoomResponse(
            chatRoom.getRoomId(),
            chatRoom.getRoomName(),
            chatRoom.getCreatedAt()
        );
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    /**
     * Joins an existing chat room.
     * POST /api/chatapp/chatrooms/{roomId}/join
     *
     * @param roomId the unique identifier of the chat room
     * @param request the request containing the participant name
     * @return JoinRoomResponse with HTTP 200 OK
     */
    @PostMapping("/{roomId}/join")
    public ResponseEntity<JoinRoomResponse> joinChatRoom(
            @PathVariable String roomId,
            @Valid @RequestBody JoinRoomRequest request) {
        
        chatRoomService.joinChatRoom(roomId, request.getParticipantName());
        
        JoinRoomResponse response = new JoinRoomResponse(
            roomId,
            request.getParticipantName(),
            true
        );
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Deletes a chat room and all associated data.
     * DELETE /api/chatapp/chatrooms/{roomId}
     *
     * @param roomId the unique identifier of the chat room to delete
     * @return HTTP 204 No Content on success
     */
    @DeleteMapping("/{roomId}")
    public ResponseEntity<Void> deleteChatRoom(@PathVariable String roomId) {
        chatRoomService.deleteChatRoom(roomId);
        return ResponseEntity.noContent().build();
    }
}
