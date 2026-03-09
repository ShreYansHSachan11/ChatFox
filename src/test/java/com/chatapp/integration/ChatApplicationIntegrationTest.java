package com.chatapp.integration;

import com.chatapp.dto.*;
import com.chatapp.model.ChatRoom;
import com.chatapp.model.Message;
import com.chatapp.service.ChatRoomService;
import com.chatapp.service.MessageService;
import com.chatapp.service.PubSubService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Integration tests for the Redis Chat Application.
 * Tests end-to-end flows with embedded Redis.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ChatApplicationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ChatRoomService chatRoomService;

    @Autowired
    private MessageService messageService;

    @Autowired
    private PubSubService pubSubService;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        // Clear Redis data before each test
        redisTemplate.getConnectionFactory().getConnection().flushAll();
    }

    @Test
    void shouldCreateRoomJoinSendMessageAndRetrieveMessages() throws Exception {
        // Step 1: Create chat room via REST API
        CreateChatRoomRequest createRequest = new CreateChatRoomRequest();
        createRequest.setRoomName("integration-test-room");

        String createResponse = mockMvc.perform(post("/api/chatapp/chatrooms")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(createRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomId").exists())
                .andExpect(jsonPath("$.roomName").value("integration-test-room"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        ChatRoomResponse roomResponse = objectMapper.readValue(createResponse, ChatRoomResponse.class);
        String roomId = roomResponse.getRoomId();

        // Step 2: Join the room via REST API
        JoinRoomRequest joinRequest = new JoinRoomRequest();
        joinRequest.setParticipantName("Alice");

        mockMvc.perform(post("/api/chatapp/chatrooms/" + roomId + "/join")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(joinRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.roomId").value(roomId))
                .andExpect(jsonPath("$.participantName").value("Alice"))
                .andExpect(jsonPath("$.success").value(true));

        // Step 3: Send message via REST API
        SendMessageRequest sendRequest = new SendMessageRequest();
        sendRequest.setParticipant("Alice");
        sendRequest.setMessage("Hello, World!");

        mockMvc.perform(post("/api/chatapp/chatrooms/" + roomId + "/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sendRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.roomId").value(roomId))
                .andExpect(jsonPath("$.message.participant").value("Alice"))
                .andExpect(jsonPath("$.message.message").value("Hello, World!"))
                .andExpect(jsonPath("$.published").value(true));

        // Step 4: Retrieve messages via REST API
        mockMvc.perform(get("/api/chatapp/chatrooms/" + roomId + "/messages")
                .param("limit", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].participant").value("Alice"))
                .andExpect(jsonPath("$[0].message").value("Hello, World!"))
                .andExpect(jsonPath("$[0].timestamp").exists());

        // Verify data in Redis directly
        assertTrue(chatRoomService.chatRoomExists(roomId));
        List<Message> messages = messageService.getRecentMessages(roomId, 10);
        assertEquals(1, messages.size());
        assertEquals("Alice", messages.get(0).getParticipant());
        assertEquals("Hello, World!", messages.get(0).getMessage());
    }

    @Test
    void shouldHandleMultipleParticipantsAndMessages() throws Exception {
        // Create room
        ChatRoom room = chatRoomService.createChatRoom("multi-user-room");
        String roomId = room.getRoomId();

        // Join multiple participants
        JoinRoomRequest joinRequest1 = new JoinRoomRequest();
        joinRequest1.setParticipantName("Alice");
        mockMvc.perform(post("/api/chatapp/chatrooms/" + roomId + "/join")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(joinRequest1)))
                .andExpect(status().isOk());

        JoinRoomRequest joinRequest2 = new JoinRoomRequest();
        joinRequest2.setParticipantName("Bob");
        mockMvc.perform(post("/api/chatapp/chatrooms/" + roomId + "/join")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(joinRequest2)))
                .andExpect(status().isOk());

        // Send multiple messages
        SendMessageRequest msg1 = new SendMessageRequest();
        msg1.setParticipant("Alice");
        msg1.setMessage("First message");
        mockMvc.perform(post("/api/chatapp/chatrooms/" + roomId + "/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(msg1)))
                .andExpect(status().isCreated());

        SendMessageRequest msg2 = new SendMessageRequest();
        msg2.setParticipant("Bob");
        msg2.setMessage("Second message");
        mockMvc.perform(post("/api/chatapp/chatrooms/" + roomId + "/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(msg2)))
                .andExpect(status().isCreated());

        SendMessageRequest msg3 = new SendMessageRequest();
        msg3.setParticipant("Alice");
        msg3.setMessage("Third message");
        mockMvc.perform(post("/api/chatapp/chatrooms/" + roomId + "/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(msg3)))
                .andExpect(status().isCreated());

        // Retrieve messages and verify order
        List<Message> messages = messageService.getRecentMessages(roomId, 10);
        assertEquals(3, messages.size());
        assertEquals("First message", messages.get(0).getMessage());
        assertEquals("Second message", messages.get(1).getMessage());
        assertEquals("Third message", messages.get(2).getMessage());
    }

    @Test
    void shouldHandlePubSubIntegration() throws Exception {
        // Create room and join
        ChatRoom room = chatRoomService.createChatRoom("pubsub-test-room");
        String roomId = room.getRoomId();

        // Set up message listener
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Message> receivedMessage = new AtomicReference<>();

        MessageListener listener = (message, pattern) -> {
            try {
                String json = new String(message.getBody());
                // Remove surrounding quotes if present (double-encoded JSON)
                if (json.startsWith("\"") && json.endsWith("\"")) {
                    json = json.substring(1, json.length() - 1).replace("\\\"", "\"");
                }
                Message msg = objectMapper.readValue(json, Message.class);
                receivedMessage.set(msg);
                latch.countDown();
            } catch (Exception e) {
                // Silently fail - test will timeout if message not received
            }
        };

        // Subscribe to the room
        pubSubService.subscribe(roomId, listener);

        // Give subscription time to register
        Thread.sleep(100);

        // Send message
        messageService.sendMessage(roomId, "TestUser", "PubSub test message");

        // Wait for message to be received
        boolean received = latch.await(5, TimeUnit.SECONDS);
        assertTrue(received, "Message should be received via Pub/Sub");

        // Verify received message
        assertNotNull(receivedMessage.get());
        assertEquals("TestUser", receivedMessage.get().getParticipant());
        assertEquals("PubSub test message", receivedMessage.get().getMessage());
        assertNotNull(receivedMessage.get().getTimestamp());

        // Cleanup
        pubSubService.unsubscribe(roomId, listener);
    }

    @Test
    void shouldDeliverMessageToMultipleSubscribers() throws Exception {
        // Create room
        ChatRoom room = chatRoomService.createChatRoom("multi-subscriber-room");
        String roomId = room.getRoomId();

        // Set up multiple listeners
        int subscriberCount = 3;
        CountDownLatch latch = new CountDownLatch(subscriberCount);
        AtomicReference<Message>[] receivedMessages = new AtomicReference[subscriberCount];

        MessageListener[] listeners = new MessageListener[subscriberCount];
        for (int i = 0; i < subscriberCount; i++) {
            final int index = i;
            receivedMessages[index] = new AtomicReference<>();
            listeners[index] = (message, pattern) -> {
                try {
                    String json = new String(message.getBody());
                    // Remove surrounding quotes if present (double-encoded JSON)
                    if (json.startsWith("\"") && json.endsWith("\"")) {
                        json = json.substring(1, json.length() - 1).replace("\\\"", "\"");
                    }
                    Message msg = objectMapper.readValue(json, Message.class);
                    receivedMessages[index].set(msg);
                    latch.countDown();
                } catch (Exception e) {
                    // Silently fail - test will timeout if message not received
                }
            };
            pubSubService.subscribe(roomId, listeners[index]);
        }

        // Give subscriptions time to register
        Thread.sleep(100);

        // Send message
        messageService.sendMessage(roomId, "Broadcaster", "Message to all");

        // Wait for all subscribers to receive
        boolean allReceived = latch.await(5, TimeUnit.SECONDS);
        assertTrue(allReceived, "All subscribers should receive the message");

        // Verify all received the same message
        for (int i = 0; i < subscriberCount; i++) {
            assertNotNull(receivedMessages[i].get(), "Subscriber " + i + " should receive message");
            assertEquals("Broadcaster", receivedMessages[i].get().getParticipant());
            assertEquals("Message to all", receivedMessages[i].get().getMessage());
        }

        // Cleanup
        for (MessageListener listener : listeners) {
            pubSubService.unsubscribe(roomId, listener);
        }
    }

    @Test
    void shouldHandleRoomDeletion() throws Exception {
        // Create room and add data
        ChatRoom room = chatRoomService.createChatRoom("room-to-delete");
        String roomId = room.getRoomId();

        chatRoomService.joinChatRoom(roomId, "Alice");
        messageService.sendMessage(roomId, "Alice", "Test message");

        // Verify room exists with data
        assertTrue(chatRoomService.chatRoomExists(roomId));
        assertEquals(1, messageService.getRecentMessages(roomId, 10).size());

        // Delete room via REST API
        mockMvc.perform(delete("/api/chatapp/chatrooms/" + roomId))
                .andExpect(status().isNoContent());

        // Verify room and all data are deleted
        assertFalse(chatRoomService.chatRoomExists(roomId));
        assertFalse(redisTemplate.hasKey("chatroom:" + roomId));
        assertFalse(redisTemplate.hasKey("chatroom:" + roomId + ":participants"));
        assertFalse(redisTemplate.hasKey("chatroom:" + roomId + ":messages"));
    }

    @Test
    void shouldReturnErrorForNonExistentRoom() throws Exception {
        String nonExistentRoomId = "non-existent-room-id";

        // Try to join non-existent room
        JoinRoomRequest joinRequest = new JoinRoomRequest();
        joinRequest.setParticipantName("Alice");
        mockMvc.perform(post("/api/chatapp/chatrooms/" + nonExistentRoomId + "/join")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(joinRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());

        // Try to send message to non-existent room
        SendMessageRequest sendRequest = new SendMessageRequest();
        sendRequest.setParticipant("Alice");
        sendRequest.setMessage("Test");
        mockMvc.perform(post("/api/chatapp/chatrooms/" + nonExistentRoomId + "/messages")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sendRequest)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());

        // Try to retrieve messages from non-existent room
        mockMvc.perform(get("/api/chatapp/chatrooms/" + nonExistentRoomId + "/messages"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void shouldHandleDuplicateRoomName() throws Exception {
        // Create first room
        CreateChatRoomRequest request1 = new CreateChatRoomRequest();
        request1.setRoomName("duplicate-test");
        mockMvc.perform(post("/api/chatapp/chatrooms")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request1)))
                .andExpect(status().isCreated());

        // Try to create room with same name
        CreateChatRoomRequest request2 = new CreateChatRoomRequest();
        request2.setRoomName("duplicate-test");
        mockMvc.perform(post("/api/chatapp/chatrooms")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request2)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error").exists());
    }

    @Test
    void shouldHandleMessageLimitParameter() throws Exception {
        // Create room and send multiple messages
        ChatRoom room = chatRoomService.createChatRoom("limit-test-room");
        String roomId = room.getRoomId();

        for (int i = 1; i <= 15; i++) {
            messageService.sendMessage(roomId, "User", "Message " + i);
        }

        // Request with limit of 5
        String response = mockMvc.perform(get("/api/chatapp/chatrooms/" + roomId + "/messages")
                .param("limit", "5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andReturn()
                .getResponse()
                .getContentAsString();

        Message[] messages = objectMapper.readValue(response, Message[].class);
        assertEquals(5, messages.length);
        assertEquals("Message 11", messages[0].getMessage()); // Last 5 messages
        assertEquals("Message 15", messages[4].getMessage());
    }

    @Test
    void shouldReturnEmptyListForRoomWithNoMessages() throws Exception {
        // Create room without messages
        ChatRoom room = chatRoomService.createChatRoom("empty-room");
        String roomId = room.getRoomId();

        mockMvc.perform(get("/api/chatapp/chatrooms/" + roomId + "/messages"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}
