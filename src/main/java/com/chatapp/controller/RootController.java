package com.chatapp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Root controller providing application information and health check.
 */
@RestController
public class RootController {
    
    /**
     * Root endpoint providing application information.
     * GET /
     *
     * @return application information with available endpoints
     */
    @GetMapping("/")
    public ResponseEntity<Map<String, Object>> root() {
        Map<String, Object> response = new HashMap<>();
        response.put("application", "Redis Chat Application");
        response.put("version", "1.0.0");
        response.put("status", "running");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("POST /api/chatapp/chatrooms", "Create a chat room");
        endpoints.put("POST /api/chatapp/chatrooms/{roomId}/join", "Join a chat room");
        endpoints.put("POST /api/chatapp/chatrooms/{roomId}/messages", "Send a message");
        endpoints.put("GET /api/chatapp/chatrooms/{roomId}/messages", "Get message history");
        endpoints.put("DELETE /api/chatapp/chatrooms/{roomId}", "Delete a chat room");
        
        response.put("endpoints", endpoints);
        
        return ResponseEntity.ok(response);
    }
}
